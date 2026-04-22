package com.demo.medicalagent.service;

import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.dto.PrivacySanitizationResult;
import com.demo.medicalagent.model.TaskContext;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class InputGovernanceAgent {

    private final PrivacyProtectionService privacyProtectionService;

    public TaskContext prepare(CaseEvaluationRequest request) {
        TaskContext context = new TaskContext();
        context.setCaseId(UUID.randomUUID().toString());

        PrivacySanitizationResult sanitizationResult = privacyProtectionService.sanitize(request);
        CaseEvaluationRequest sanitizedRequest = sanitizationResult.getSanitizedRequest();
        context.setSanitizedRequest(sanitizedRequest);
        context.setPrivacySource(sanitizationResult.getSource());
        context.getWarnings().addAll(sanitizationResult.getWarnings());

        List<String> missingModalities = new ArrayList<>();
        if (!StringUtils.hasText(sanitizedRequest.getCtSummary())) {
            missingModalities.add("ctSummary");
        }
        if (!StringUtils.hasText(sanitizedRequest.getAdmissionRecord())) {
            missingModalities.add("admissionRecord");
        }
        if (!StringUtils.hasText(sanitizedRequest.getCourseRecord())) {
            missingModalities.add("courseRecord");
        }
        if (!StringUtils.hasText(sanitizedRequest.getCheckIndicators())) {
            missingModalities.add("checkIndicators");
        }

        context.setMissingModalities(missingModalities);
        context.setModalityComplete(missingModalities.isEmpty());
        return context;
    }
}
