package com.demo.medicalagent.service;

import com.demo.medicalagent.config.MedicalAgentProperties;
import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.dto.LoraReasoningResult;
import com.demo.medicalagent.dto.MultimodalScoreResult;
import com.demo.medicalagent.model.TaskContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScoringAgent {

    private final LoraReasoningService loraReasoningService;
    private final PythonMultimodalModelClient pythonMultimodalModelClient;
    private final MedicalAgentProperties properties;

    public void score(TaskContext context) {
        CaseEvaluationRequest request = context.getSanitizedRequest();
        LoraReasoningResult loraResult = loraReasoningService.score(request, !context.isModalityComplete());
        context.setLoraScore(loraResult.getScore());
        context.setLoraSource(loraResult.getSource());
        context.getWarnings().addAll(loraResult.getAdvice());

        if (context.isModalityComplete()) {
            MultimodalScoreResult multimodalResult = pythonMultimodalModelClient.score(request);
            context.setMultimodalScore(multimodalResult.getScore());
            context.setMultimodalSource(multimodalResult.getSource());
            double finalScore = properties.getScoring().getMultimodalWeight() * multimodalResult.getScore()
                    + properties.getScoring().getLoraWeight() * loraResult.getScore();
            context.setFinalScore(round(finalScore));
            context.setScoringStrategy("multimodal+llm");
        } else {
            context.setFinalScore(loraResult.getScore());
            context.setScoringStrategy("llm-only");
        }

        if (!context.isModalityComplete()) {
            context.getWarnings().add("当前输入模态不完整，已仅使用 LoRA/LLM 兜底评分。");
        }
    }

    private double round(double score) {
        return Math.round(score * 100.0) / 100.0;
    }
}
