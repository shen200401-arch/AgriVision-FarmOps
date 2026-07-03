package com.lxy.agrivision.workorder.controller;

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

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WorkOrderManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldManageManualWorkOrderLifecycle() throws Exception {
        String token = loginAndGetToken();

        mockMvc.perform(get("/api/auth/profile").header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.permissions", hasItem("workorder:order:add")))
                .andExpect(jsonPath("$.data.permissions", hasItem("workorder:order:complete")));

        long id = createJsonAndGetId("/api/workorders", token, manualBody("manual"));
        mockMvc.perform(get("/api/workorders/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.sourceType").value("MANUAL"))
                .andExpect(jsonPath("$.data.processes", hasSize(2)));

        mockMvc.perform(get("/api/workorders/page")
                        .param("status", "pending")
                        .param("priority", "urgent")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(id));

        mockMvc.perform(get("/api/workorders/my/page")
                        .param("workType", "disease_control")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(id));

        Map<String, Object> update = manualBody("updated");
        update.put("priority", "HIGH");
        performJson(put("/api/workorders/{id}", id), token, update)
                .andExpect(status().isOk());
        performJson(put("/api/workorders/{id}/assign", id), token,
                Map.of("assigneeId", 1, "comment", "继续由管理员处理"))
                .andExpect(status().isOk());
        performJson(put("/api/workorders/{id}/start", id), token,
                Map.of("comment", "已到达地块开始处理"))
                .andExpect(status().isOk());
        performJson(put("/api/workorders/{id}/complete", id), token,
                Map.of("result", "已清除病叶并完成通风消毒", "comment", "处理完成"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/workorders/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.result").value("已清除病叶并完成通风消毒"))
                .andExpect(jsonPath("$.data.processes", hasSize(6)));

        mockMvc.perform(delete("/api/workorders/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/workorders/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isNotFound());
        logout(token);
    }

    @Test
    void shouldCreateWorkOrderFromDiagnosisAndRejectInvalidOperations() throws Exception {
        String token = loginAndGetToken();
        long diagnosisRecordId = uploadDiagnosis(token);
        Map<String, Object> body = manualBody("diagnosis");
        body.remove("farmId");
        body.remove("greenhouseId");
        body.remove("plotId");
        body.remove("cropBatchId");
        body.put("sourceType", "diagnosis");
        body.put("diagnosisRecordId", diagnosisRecordId);
        body.put("workType", "DISEASE_CONTROL");

        long id = createJsonAndGetId("/api/workorders", token, body);
        mockMvc.perform(get("/api/workorders/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sourceType").value("DIAGNOSIS"))
                .andExpect(jsonPath("$.data.diagnosisRecordId").value(diagnosisRecordId))
                .andExpect(jsonPath("$.data.farmId").value(1));

        performJson(put("/api/workorders/{id}/complete", id), token,
                Map.of("result", "未开始不允许直接完成"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("只有处理中工单可以完成"));

        performJson(put("/api/workorders/{id}/cancel", id), token,
                Map.of("reason", "专家要求重新拍照后再派单"))
                .andExpect(status().isOk());
        performJson(put("/api/workorders/{id}", id), token, body)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("已结束工单不能修改"));

        mockMvc.perform(delete("/api/workorders/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/diagnosis/records/{id}", diagnosisRecordId).header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        logout(token);
    }

    @Test
    void shouldCreateWorkOrderByDiagnosisSuggestionEndpoint() throws Exception {
        String token = loginAndGetToken();
        long diagnosisRecordId = uploadDiagnosis(token);

        mockMvc.perform(get("/api/workorders/options").header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.workTypes[0].value").isNotEmpty());

        mockMvc.perform(get("/api/workorders/diagnosis/{id}/suggestion", diagnosisRecordId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sourceType").value("DIAGNOSIS"))
                .andExpect(jsonPath("$.data.diagnosisRecordId").value(diagnosisRecordId))
                .andExpect(jsonPath("$.data.title").isNotEmpty())
                .andExpect(jsonPath("$.data.description").isNotEmpty());

        long orderId = createJsonAndGetId("/api/workorders/diagnosis/" + diagnosisRecordId, token,
                Map.of("assigneeId", 1));
        mockMvc.perform(get("/api/workorders/{id}", orderId).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sourceType").value("DIAGNOSIS"))
                .andExpect(jsonPath("$.data.diagnosisRecordId").value(diagnosisRecordId))
                .andExpect(jsonPath("$.data.assigneeId").value(1));

        performJson(post("/api/workorders/diagnosis/{id}", diagnosisRecordId), token, Map.of("assigneeId", 1))
                .andExpect(status().isConflict());

        performJson(put("/api/workorders/{id}/cancel", orderId), token,
                Map.of("reason", "测试完成后取消诊断派生工单"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/workorders/{id}", orderId).header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/diagnosis/records/{id}", diagnosisRecordId).header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        logout(token);
    }

    @Test
    void shouldRejectInvalidManualWorkOrderAndForbiddenUser() throws Exception {
        String token = loginAndGetToken();
        Map<String, Object> body = manualBody("invalid");
        body.remove("plotId");
        performJson(post("/api/workorders"), token, body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("手工工单必须选择农场、温室和地块"));
        logout(token);
    }

    @Test
    @WithMockUser(username = "limited-user", authorities = "farm:base:list")
    void shouldRejectUserWithoutWorkOrderPermission() throws Exception {
        mockMvc.perform(get("/api/workorders/page"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    private Map<String, Object> manualBody(String suffix) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("title", "番茄病叶处理工单-" + suffix);
        body.put("sourceType", "manual");
        body.put("farmId", 1);
        body.put("greenhouseId", 1);
        body.put("plotId", 1);
        body.put("cropBatchId", 1);
        body.put("assigneeId", 1);
        body.put("workType", "disease_control");
        body.put("priority", "urgent");
        body.put("dueTime", LocalDateTime.now().plusDays(2).withNano(0).toString());
        body.put("description", "巡检发现疑似病叶，需要清除病叶并加强温室通风。");
        return body;
    }

    private long uploadDiagnosis(String token) throws Exception {
        MockMultipartFile request = new MockMultipartFile(
                "request", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(Map.of(
                        "farmId", 1,
                        "greenhouseId", 1,
                        "plotId", 1,
                        "cropBatchId", 1,
                        "remark", "工单集成测试诊断记录")));
        MockMultipartFile image = new MockMultipartFile(
                "files", "workorder-leaf.png", "image/png", validPngBytes());
        MvcResult result = mockMvc.perform(multipart("/api/diagnosis/records/upload")
                        .file(request).file(image).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isNumber())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").asLong();
    }

    private byte[] validPngBytes() {
        return new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52};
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
