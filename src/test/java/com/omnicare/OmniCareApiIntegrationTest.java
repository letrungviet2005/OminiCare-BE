package com.omnicare;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:omnicare-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class OmniCareApiIntegrationTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String bearerToken;

    @BeforeEach
    void authenticate() throws Exception {
        String response = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@omnicare.ai","password":"Admin123!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        bearerToken = "Bearer " + json.get("token").asText();
    }

    @Test
    void protectedResidentLookupReturnsDatabaseRecord() throws Exception {
        mvc.perform(get("/api/residents/1").header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.healthMetrics.heartRate").isNumber());
    }

    @Test
    void alertCanBeAcknowledgedAndQueriedByAlias() throws Exception {
        mvc.perform(post("/api/alerts/AL-241/acknowledge").header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("in_progress"));

        mvc.perform(get("/api/alerts")
                        .header("Authorization", bearerToken)
                        .param("status", "acknowledged"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", greaterThan(0)))
                .andExpect(jsonPath("$.data[0].status").value("in_progress"));
    }

    @Test
    void reportAndSettingsWorkflowIsAvailableToFrontend() throws Exception {
        String report = mvc.perform(post("/api/reports")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"monthly\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("completed"))
                .andReturn().getResponse().getContentAsString();
        String reportId = objectMapper.readTree(report).get("id").asText();

        mvc.perform(get("/api/reports/{id}/download", reportId).header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN));

        mvc.perform(put("/api/settings/detection")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "maintenance":false,
                                  "autoBackup":true,
                                  "energySaving":true,
                                  "fallSensitivity":85,
                                  "heartRateThreshold":110,
                                  "inactivityHours":6,
                                  "videoQuality":"1080p"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fallSensitivity").value(85))
                .andExpect(jsonPath("$.energySaving").value(true));
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mvc.perform(get("/api/dashboard/stats"))
                .andExpect(status().isForbidden());
    }
}
