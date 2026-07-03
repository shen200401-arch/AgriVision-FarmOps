package com.lxy.agrivision.farm.controller;

import com.fasterxml.jackson.databind.JsonNode;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FarmManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldQuerySeedDataAndFarmPermissions() throws Exception {
        String token = loginAndGetToken();

        mockMvc.perform(get("/api/auth/profile").header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.permissions", hasItem("farm:base:list")))
                .andExpect(jsonPath("$.data.permissions", hasItem("farm:crop-batch:status")));

        mockMvc.perform(get("/api/farm/bases/page")
                        .param("keyword", "智慧番茄")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").isNumber())
                .andExpect(jsonPath("$.data.records[0].farmCode").value("FARM-BJ-001"));

        mockMvc.perform(get("/api/farm/greenhouses/list-by-farm/1")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].farmName").value("北京智慧番茄示范基地"));

        mockMvc.perform(get("/api/farm/greenhouses/page")
                        .param("farmId", "1")
                        .param("greenhouseType", "GLASS")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].greenhouseCode").value("GH-BJ-001"));

        mockMvc.perform(get("/api/farm/plots/list-by-greenhouse/1")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].greenhouseName").value("智能玻璃温室 A1"));

        mockMvc.perform(get("/api/farm/plots/page")
                        .param("farmId", "1")
                        .param("greenhouseId", "1")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].plotCode").value("PLOT-BJ-001"));

        mockMvc.perform(get("/api/farm/crop-batches/list-by-plot/1")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].batchCode").value("TOM-2026-001"));

        mockMvc.perform(get("/api/farm/crop-batches/page")
                        .param("plotId", "1")
                        .param("status", "growing")
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].batchCode").value("TOM-2026-001"));

        logout(token);
    }

    @Test
    void shouldManageCompleteFarmHierarchy() throws Exception {
        String token = loginAndGetToken();
        String suffix = Long.toString(System.nanoTime());

        Map<String, Object> farm = new LinkedHashMap<>();
        farm.put("farmName", "集成测试农场");
        farm.put("farmCode", "FARM-T-" + suffix);
        farm.put("province", "山东省");
        farm.put("city", "潍坊市");
        farm.put("district", "寿光市");
        farm.put("address", "测试园区 1 号");
        farm.put("managerName", "测试负责人");
        farm.put("managerPhone", "13800000002");
        farm.put("areaMu", 20.50);
        farm.put("description", "集成测试数据");
        farm.put("status", 1);
        long farmId = createAndGetId("/api/farm/bases", token, farm);

        Map<String, Object> greenhouse = new LinkedHashMap<>();
        greenhouse.put("farmId", farmId);
        greenhouse.put("greenhouseName", "集成测试温室");
        greenhouse.put("greenhouseCode", "GH-T-" + suffix);
        greenhouse.put("greenhouseType", "FILM");
        greenhouse.put("areaMu", 8.20);
        greenhouse.put("managerName", "温室负责人");
        greenhouse.put("status", 1);
        greenhouse.put("description", "测试温室");

        updateEnableStatus("/api/farm/bases/{id}/status", farmId, 0, token);
        createExpectingConflict("/api/farm/greenhouses", token, greenhouse);
        updateEnableStatus("/api/farm/bases/{id}/status", farmId, 1, token);
        long greenhouseId = createAndGetId("/api/farm/greenhouses", token, greenhouse);

        Map<String, Object> plot = new LinkedHashMap<>();
        plot.put("farmId", farmId);
        plot.put("greenhouseId", greenhouseId);
        plot.put("plotName", "集成测试地块");
        plot.put("plotCode", "PLOT-T-" + suffix);
        plot.put("areaMu", 3.40);
        plot.put("soilType", "壤土");
        plot.put("irrigationType", "DRIP");
        plot.put("status", 1);
        plot.put("description", "测试地块");

        updateEnableStatus("/api/farm/greenhouses/{id}/status", greenhouseId, 0, token);
        createExpectingConflict("/api/farm/plots", token, plot);
        updateEnableStatus("/api/farm/greenhouses/{id}/status", greenhouseId, 1, token);
        long plotId = createAndGetId("/api/farm/plots", token, plot);

        Map<String, Object> batch = new LinkedHashMap<>();
        batch.put("farmId", farmId);
        batch.put("greenhouseId", greenhouseId);
        batch.put("plotId", plotId);
        batch.put("cropName", "番茄");
        batch.put("variety", "樱桃番茄");
        batch.put("batchCode", "TOM-T-" + suffix);
        batch.put("plantingDate", "2026-04-01");
        batch.put("expectedHarvestDate", "2026-08-01");
        batch.put("growthStage", "seedling");
        batch.put("status", "planned");
        batch.put("description", "测试批次");

        updateEnableStatus("/api/farm/plots/{id}/status", plotId, 0, token);
        createExpectingConflict("/api/farm/crop-batches", token, batch);
        updateEnableStatus("/api/farm/plots/{id}/status", plotId, 1, token);
        long batchId = createAndGetId("/api/farm/crop-batches", token, batch);

        mockMvc.perform(get("/api/farm/crop-batches/{id}", batchId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.farmName").value("集成测试农场"))
                .andExpect(jsonPath("$.data.greenhouseName").value("集成测试温室"))
                .andExpect(jsonPath("$.data.plotName").value("集成测试地块"))
                .andExpect(jsonPath("$.data.growthStage").value("SEEDLING"))
                .andExpect(jsonPath("$.data.status").value("PLANNED"));

        mockMvc.perform(put("/api/farm/crop-batches/{id}/status", batchId)
                        .header(authHeader(), bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"HARVESTED\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/farm/bases/{id}", farmId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));

        deleteSuccessfully("/api/farm/crop-batches/{id}", batchId, token);
        deleteSuccessfully("/api/farm/plots/{id}", plotId, token);
        deleteSuccessfully("/api/farm/greenhouses/{id}", greenhouseId, token);
        deleteSuccessfully("/api/farm/bases/{id}", farmId, token);

        mockMvc.perform(get("/api/farm/bases/{id}", farmId)
                        .header(authHeader(), bearer(token)))
                .andExpect(status().isNotFound());

        logout(token);
    }

    @Test
    void shouldRejectGreenhouseForMissingFarm() throws Exception {
        String token = loginAndGetToken();
        String body = """
                {
                  "farmId": 999999999,
                  "greenhouseName": "无效温室",
                  "greenhouseCode": "GH-INVALID-001",
                  "greenhouseType": "FILM",
                  "areaMu": 2.5,
                  "status": 1
                }
                """;

        mockMvc.perform(post("/api/farm/greenhouses")
                        .header(authHeader(), bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("所属农场不存在"));

        logout(token);
    }

    @Test
    @WithMockUser(username = "limited-user", authorities = "system:user:list")
    void shouldRejectUserWithoutFarmPermission() throws Exception {
        mockMvc.perform(get("/api/farm/bases/page"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    private long createAndGetId(String uri, String token, Object body) throws Exception {
        MvcResult result = mockMvc.perform(post(uri)
                        .header(authHeader(), bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isNumber())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.path("data").asLong();
    }

    private void deleteSuccessfully(String uri, long id, String token) throws Exception {
        mockMvc.perform(delete(uri, id).header(authHeader(), bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    private void createExpectingConflict(String uri, String token, Object body) throws Exception {
        mockMvc.perform(post(uri)
                        .header(authHeader(), bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));
    }

    private void updateEnableStatus(String uri, long id, int statusValue, String token) throws Exception {
        mockMvc.perform(put(uri, id)
                        .header(authHeader(), bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":" + statusValue + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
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
