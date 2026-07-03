package com.lxy.agrivision.knowledge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class KnowledgeArticleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldQuerySeedKnowledgeAndManageArticleLifecycle() throws Exception {
        String token = loginAndGetToken();

        mockMvc.perform(get("/api/auth/profile").header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.permissions", hasItem("knowledge:article:list")))
                .andExpect(jsonPath("$.data.permissions", hasItem("knowledge:article:add")));

        mockMvc.perform(get("/api/knowledge/articles/options").header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sourceTypes", hasSize(4)))
                .andExpect(jsonPath("$.data.publishStatuses", hasSize(3)))
                .andExpect(jsonPath("$.data.growthStages", hasSize(6)))
                .andExpect(jsonPath("$.data.severityLevels", hasSize(4)));

        mockMvc.perform(get("/api/knowledge/articles/page")
                        .param("keyword", "晚疫病")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").isNumber());

        Map<String, Object> body = articleBody("KB-TEST-" + System.nanoTime());
        long id = createJsonAndGetId("/api/knowledge/articles", token, body);

        body.put("title", "测试知识库文章-更新");
        body.put("publishStatus", "PUBLISHED");
        performJson(put("/api/knowledge/articles/{id}", id), token, body)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/knowledge/articles/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("测试知识库文章-更新"))
                .andExpect(jsonPath("$.data.diseaseName").value("Early blight"))
                .andExpect(jsonPath("$.data.viewCount").isNumber());

        performJson(put("/api/knowledge/articles/{id}/publish-status", id), token,
                        Map.of("publishStatus", "ARCHIVED"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/knowledge/articles/page")
                        .param("publishStatus", "archived")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].publishStatus").value("ARCHIVED"));

        mockMvc.perform(delete("/api/knowledge/articles/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/knowledge/articles/{id}", id).header(authHeader(), bearer(token)))
                .andExpect(status().isNotFound());
        logout(token);
    }

    @Test
    void shouldRejectInvalidKnowledgeArticleEnums() throws Exception {
        String token = loginAndGetToken();
        Map<String, Object> body = articleBody("KB-INVALID-" + System.nanoTime());
        body.put("severityLevel", "UNKNOWN");
        performJson(post("/api/knowledge/articles"), token, body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("严重程度不正确"));
        logout(token);
    }

    @Test
    @WithMockUser(username = "limited-user", authorities = "farm:base:list")
    void shouldRejectUserWithoutKnowledgePermission() throws Exception {
        mockMvc.perform(get("/api/knowledge/articles/page"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    private Map<String, Object> articleBody(String code) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("articleCode", code);
        body.put("title", "测试知识库文章");
        body.put("diseaseId", 1);
        body.put("cropName", "番茄");
        body.put("applicableStage", "WHOLE_PERIOD");
        body.put("severityLevel", "HIGH");
        body.put("sourceType", "PLATFORM");
        body.put("publishStatus", "DRAFT");
        body.put("summary", "用于验证知识库文章生命周期的测试摘要。");
        body.put("symptomKeywords", "测试,病斑");
        body.put("causeAnalysis", "测试成因分析");
        body.put("preventionMeasures", "保持温室通风，及时清除病残体。");
        body.put("treatmentPlan", "发现病叶后及时摘除并记录复查。");
        body.put("medicationAdvice", "按当地植保登记要求执行。");
        body.put("farmingAdvice", "避免过密定植。");
        body.put("referenceSource", "集成测试");
        body.put("authorName", "tester");
        body.put("sortOrder", 99);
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
