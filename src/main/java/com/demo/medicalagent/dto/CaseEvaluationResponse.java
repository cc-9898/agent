package com.demo.medicalagent.dto;

import com.demo.medicalagent.model.RiskLevel;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CaseEvaluationResponse {
    String caseId;
    boolean modalityComplete;
    List<String> missingModalities;
    Double multimodalScore;
    double loraScore;
    double finalScore;
    RiskLevel riskLevel;
    boolean humanReviewRequired;
    String summary;
    List<String> advice;
}
