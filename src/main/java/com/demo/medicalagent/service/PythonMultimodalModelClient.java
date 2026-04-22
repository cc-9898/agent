package com.demo.medicalagent.service;

import com.demo.medicalagent.config.MedicalAgentProperties;
import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.dto.MultimodalScoreResult;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class PythonMultimodalModelClient {

    private final MedicalAgentProperties properties;

    public MultimodalScoreResult score(CaseEvaluationRequest request) {
        if (!StringUtils.hasText(properties.getMultimodal().getEndpoint())) {
            return localFallback(request, "python-placeholder");
        }

        try {
            RestClient client = RestClient.builder()
                    .baseUrl(properties.getMultimodal().getEndpoint())
                    .build();
            Map<String, Object> response = client.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(Map.class);
            Object scoreValue = response == null ? null : response.get("score");
            double score = scoreValue instanceof Number number ? number.doubleValue() : 0.0;
            return MultimodalScoreResult.builder()
                    .score(clamp(score))
                    .source("python-http")
                    .fallbackUsed(false)
                    .build();
        } catch (Exception ex) {
            return localFallback(request, "python-fallback-after-http-error");
        }
    }

    private MultimodalScoreResult localFallback(CaseEvaluationRequest request, String source) {
        String text = String.join(" ",
                safe(request.getCtSummary()),
                safe(request.getAdmissionRecord()),
                safe(request.getCourseRecord()),
                safe(request.getCheckIndicators()));
        double score = 0.20;
        score += contains(text, "磨玻璃") ? 0.18 : 0;
        score += contains(text, "实变") ? 0.18 : 0;
        score += contains(text, "渗出") ? 0.18 : 0;
        score += contains(text, "斑片影") ? 0.16 : 0;
        score += contains(text, "感染") ? 0.12 : 0;
        score += contains(text, "血氧下降") ? 0.12 : 0;
        score += contains(text, "呼吸困难") ? 0.12 : 0;
        return MultimodalScoreResult.builder()
                .score(clamp(score))
                .source(source)
                .fallbackUsed(true)
                .build();
    }

    private boolean contains(String text, String keyword) {
        return text.contains(keyword);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private double clamp(double score) {
        double bounded = Math.max(0.05, Math.min(0.98, score));
        return Math.round(bounded * 100.0) / 100.0;
    }
}
