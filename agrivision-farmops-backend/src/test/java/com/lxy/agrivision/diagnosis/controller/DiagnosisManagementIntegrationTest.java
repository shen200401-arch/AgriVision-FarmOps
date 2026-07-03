package com.lxy.agrivision.diagnosis.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DiagnosisManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldManageDiseaseCategory() throws Exception {
        String token = loginAndGetToken();
        String suffix = Long.toString(System.nanoTime());
        Map<String, Object> body = diseaseBody("Test disease", "TEST_DISEASE_" + suffix, 20);

        long id = createJsonAndGetId("/api/diagnosis/diseases", token, body);
        body.put("diseaseName", "Updated test disease");
        body.put("severityLevel", "HIGH");
        performJson(put("/api/diagnosis/diseases/{id}", id), token, body)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/diagnosis/diseases/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.diseaseName").value("Updated test disease"))
                .andExpect(jsonPath("$.data.severityLevel").value("HIGH"));

        performJson(put("/api/diagnosis/diseases/{id}/status", id), token, Map.of("status", 0))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/diagnosis/diseases/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/diagnosis/diseases/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isNotFound());
        logout(token);
    }

    @Test
    void shouldUploadDiagnoseReviewCorrectAndDelete() throws Exception {
        String token = loginAndGetToken();

        mockMvc.perform(get("/api/auth/profile").header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.permissions", hasItem("diagnosis:record:upload")))
                .andExpect(jsonPath("$.data.permissions", hasItem("diagnosis:record:review")));

        mockMvc.perform(get("/api/diagnosis/diseases/enabled").header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(8)));

        long recordId = uploadValidPng(token, "diagnosis-leaf.png");
        MvcResult detailResult = mockMvc.perform(get("/api/diagnosis/records/{id}", recordId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REVIEW_PENDING"))
                .andExpect(jsonPath("$.data.aiDiseaseId").isNumber())
                .andExpect(jsonPath("$.data.aiConfidence").isNumber())
                .andExpect(jsonPath("$.data.images", hasSize(1)))
                .andExpect(jsonPath("$.data.images[0].originalName").value("diagnosis-leaf.png"))
                .andReturn();
        JsonNode detail = objectMapper.readTree(detailResult.getResponse().getContentAsString()).path("data");
        String fileUrl = detail.path("images").get(0).path("fileUrl").asText();

        mockMvc.perform(get(fileUrl))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(validPngBytes()));

        Map<String, Object> review = new LinkedHashMap<>();
        review.put("reviewResult", "PASSED");
        review.put("correctedDiseaseId", 1);
        review.put("correctedSeverity", "HIGH");
        review.put("correctedSuggestion", "专家确认后建议及时清除病叶并加强通风。");
        review.put("reviewComment", "AI 结果已由专家复核");
        performJson(put("/api/diagnosis/records/{id}/review", recordId), token, review)
                .andExpect(status().isOk());

        Map<String, Object> correction = new LinkedHashMap<>();
        correction.put("diseaseId", 8);
        correction.put("severity", "LOW");
        correction.put("suggestion", "人工复查未见典型病害症状，建议继续巡检。");
        correction.put("comment", "人工修正为健康叶片");
        performJson(put("/api/diagnosis/records/{id}/correct", recordId), token, correction)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/diagnosis/records/{id}", recordId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REVIEW_PASSED"))
                .andExpect(jsonPath("$.data.finalDiseaseName").value("Healthy"))
                .andExpect(jsonPath("$.data.finalSeverity").value("LOW"))
                .andExpect(jsonPath("$.data.reviews", hasSize(2)));

        mockMvc.perform(get("/api/diagnosis/records/page")
                        .param("farmId", "1")
                        .param("diseaseId", "8")
                        .param("severity", "low")
                        .param("status", "review_passed")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(recordId));

        mockMvc.perform(delete("/api/diagnosis/records/{id}", recordId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get(fileUrl)).andExpect(status().isNotFound());
        logout(token);
    }

    @Test
    void shouldRejectInvalidImageAndRequireRejectReason() throws Exception {
        String token = loginAndGetToken();
        MockMultipartFile request = requestPart();
        MockMultipartFile invalid = new MockMultipartFile(
                "files", "leaf.png", "image/png", "not-an-image".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/diagnosis/records/upload")
                        .file(request).file(invalid).header(authHeader(), bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("图片文件内容格式不正确"));

        long recordId = uploadValidPng(token, "reject-leaf.png");
        performJson(put("/api/diagnosis/records/{id}/review", recordId), token,
                Map.of("reviewResult", "REJECTED"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("审核驳回时必须填写原因"));

        performJson(put("/api/diagnosis/records/{id}/review", recordId), token,
                Map.of("reviewResult", "REJECTED", "reviewComment", "图片模糊，请重新上传"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/diagnosis/records/{id}", recordId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REVIEW_REJECTED"));
        mockMvc.perform(delete("/api/diagnosis/records/{id}", recordId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        logout(token);
    }

    @Test
    @WithMockUser(username = "limited-user", authorities = "farm:base:list")
    void shouldRejectUserWithoutDiagnosisPermission() throws Exception {
        mockMvc.perform(get("/api/diagnosis/records/page"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    private long uploadValidPng(String token, String originalName) throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "files", originalName, "image/png", validPngBytes());
        MvcResult result = mockMvc.perform(multipart("/api/diagnosis/records/upload")
                        .file(requestPart()).file(image).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isNumber())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").asLong();
    }

    private MockMultipartFile requestPart() throws Exception {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("farmId", 1);
        request.put("greenhouseId", 1);
        request.put("plotId", 1);
        request.put("cropBatchId", 1);
        request.put("remark", "集成测试诊断记录");
        return new MockMultipartFile(
                "request", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(request));
    }

    private byte[] validPngBytes() {
        return new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52};
    }

    private Map<String, Object> diseaseBody(String name, String code, int sort) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("diseaseName", name);
        body.put("diseaseCode", code);
        body.put("diseaseType", "OTHER");
        body.put("symptomDescription", "测试症状");
        body.put("preventionAdvice", "测试建议");
        body.put("severityLevel", "MEDIUM");
        body.put("status", 1);
        body.put("sortOrder", sort);
        return body;
    }

    private long createJsonAndGetId(String uri, String token, Object body) throws Exception {
        MvcResult result = performJson(post(uri), token, body)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isNumber())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").asLong();
    }

    private org.springframework.test.web.servlet.ResultActions performJson(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder,
            String token, Object body) throws Exception {
        return mockMvc.perform(builder.header(authHeader(), bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private String loginAndGetToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("token").asText();
    }

    private void logout(String token) throws Exception {
        mockMvc.perform(post("/api/auth/logout").header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
    }

    private String authHeader() {
        return "Authorization";
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
