package com.demo.medicalagent.service;

import com.demo.medicalagent.dto.CaseEvaluationResponse;
import com.demo.medicalagent.model.TaskContext;
import org.springframework.stereotype.Component;

@Component
public class InterventionAgent {

    public CaseEvaluationResponse buildResponse(TaskContext context) {
        return CaseEvaluationResponse.builder()
                .caseId(context.getCaseId())
                .modalityComplete(context.isModalityComplete())
                .missingModalities(context.getMissingModalities())
                .multimodalScore(context.getMultimodalScore())
                .loraScore(context.getLoraScore())
                .finalScore(context.getFinalScore())
                .riskLevel(context.getRiskLevel())
                .humanReviewRequired(context.isHumanReviewRequired())
                .summary(context.getSummary())
                .advice(context.getAdvice())
                .build();
    }
}
