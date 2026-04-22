package com.demo.medicalagent.service;

import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.model.TaskContext;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ScoringAgent {

    public void score(TaskContext context) {
        CaseEvaluationRequest request = context.getSanitizedRequest();
        double loraScore = estimateLoraScore(request);
        context.setLoraScore(loraScore);

        if (context.isModalityComplete()) {
            double multimodalScore = estimateMultimodalScore(request);
            context.setMultimodalScore(multimodalScore);
            context.setFinalScore(round(0.7 * multimodalScore + 0.3 * loraScore));
        } else {
            context.setFinalScore(loraScore);
        }
    }

    private double estimateLoraScore(CaseEvaluationRequest request) {
        String text = join(request.getAdmissionRecord(), request.getCourseRecord(), request.getCheckIndicators());
        double score = 0.18;
        score += weight(text, "发热", 0.15);
        score += weight(text, "高热", 0.10);
        score += weight(text, "咳嗽", 0.12);
        score += weight(text, "咳痰", 0.08);
        score += weight(text, "呼吸困难", 0.18);
        score += weight(text, "胸痛", 0.08);
        score += weight(text, "白细胞升高", 0.10);
        score += weight(text, "c反应蛋白升高", 0.10);
        score += weight(text, "降钙素原升高", 0.12);
        score += weight(text, "血氧下降", 0.15);
        return clamp(score);
    }

    private double estimateMultimodalScore(CaseEvaluationRequest request) {
        String text = join(request.getCtSummary(), request.getAdmissionRecord(), request.getCourseRecord(), request.getCheckIndicators());
        double score = 0.20;
        score += weight(text, "磨玻璃", 0.18);
        score += weight(text, "斑片影", 0.16);
        score += weight(text, "渗出", 0.18);
        score += weight(text, "实变", 0.18);
        score += weight(text, "感染", 0.12);
        score += weight(text, "双肺", 0.08);
        score += weight(text, "呼吸困难", 0.12);
        score += weight(text, "血氧下降", 0.12);
        return clamp(score);
    }

    private double weight(String text, String keyword, double weight) {
        return text.contains(keyword.toLowerCase(Locale.ROOT)) ? weight : 0.0;
    }

    private String join(String... values) {
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            if (value != null) {
                builder.append(value.toLowerCase(Locale.ROOT)).append(' ');
            }
        }
        return builder.toString();
    }

    private double clamp(double score) {
        return round(Math.max(0.05, Math.min(0.98, score)));
    }

    private double round(double score) {
        return Math.round(score * 100.0) / 100.0;
    }
}
