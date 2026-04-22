package com.demo.medicalagent;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CaseEvaluationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnHighRiskWhenFullModalitiesContainStrongSignals() throws Exception {
        String requestBody = """
                {
                  "ctSummary": "双肺可见磨玻璃影并伴随局部实变",
                  "admissionRecord": "患者发热、咳嗽并有呼吸困难",
                  "courseRecord": "病程中高热持续，血氧下降",
                  "checkIndicators": "白细胞升高，C反应蛋白升高"
                }
                """;

        mockMvc.perform(post("/api/v1/cases/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modalityComplete").value(true))
                .andExpect(jsonPath("$.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.humanReviewRequired").value(true))
                .andExpect(jsonPath("$.scoringStrategy").value("multimodal+llm"))
                .andExpect(jsonPath("$.privacySource").value("local-regex"));
    }

    @Test
    void shouldFlagIncompleteModalitiesWhenCtIsMissing() throws Exception {
        String requestBody = """
                {
                  "admissionRecord": "患者低热伴轻微咳嗽",
                  "courseRecord": "症状3天，无明显加重",
                  "checkIndicators": "暂未见明显异常"
                }
                """;

        mockMvc.perform(post("/api/v1/cases/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modalityComplete").value(false))
                .andExpect(jsonPath("$.missingModalities[0]").value("ctSummary"))
                .andExpect(jsonPath("$.scoringStrategy").value("llm-only"));
    }

    @Test
    void shouldContinueConsultationAfterEvaluation() throws Exception {
        String requestBody = """
                {
                  "ctSummary": "双肺可见磨玻璃影",
                  "admissionRecord": "患者发热、咳嗽",
                  "courseRecord": "症状持续3天",
                  "checkIndicators": "白细胞升高"
                }
                """;

        String evaluateResponse = mockMvc.perform(post("/api/v1/cases/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode node = objectMapper.readTree(evaluateResponse);
        String caseId = node.get("caseId").asText();

        String chatBody = """
                {
                  "message": "我现在最需要注意什么？"
                }
                """;

        mockMvc.perform(post("/api/v1/cases/" + caseId + "/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chatBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caseId").value(caseId))
                .andExpect(jsonPath("$.source").value(Matchers.anyOf(
                        Matchers.startsWith("local-chat-fallback"),
                        Matchers.startsWith("spring-ai:")
                )));
    }
}
