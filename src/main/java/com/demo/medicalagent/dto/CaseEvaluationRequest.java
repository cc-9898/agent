package com.demo.medicalagent.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CaseEvaluationRequest {

    private String ctSummary;

    @NotBlank(message = "admissionRecord is required")
    private String admissionRecord;

    @NotBlank(message = "courseRecord is required")
    private String courseRecord;

    @NotBlank(message = "checkIndicators is required")
    private String checkIndicators;
}
