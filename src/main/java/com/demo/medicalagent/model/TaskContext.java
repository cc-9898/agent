package com.demo.medicalagent.model;

import com.demo.medicalagent.dto.CaseEvaluationRequest;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class TaskContext {
    private String caseId;
    private CaseEvaluationRequest sanitizedRequest;
    private boolean modalityComplete;
    private List<String> missingModalities = new ArrayList<>();
    private Double multimodalScore;
    private double loraScore;
    private double finalScore;
    private RiskLevel riskLevel;
    private boolean humanReviewRequired;
    private String summary;
    private List<String> advice = new ArrayList<>();
}
