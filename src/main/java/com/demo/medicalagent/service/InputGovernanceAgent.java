package com.demo.medicalagent.service;

import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.model.TaskContext;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class InputGovernanceAgent {

    public TaskContext prepare(CaseEvaluationRequest request) {
        TaskContext context = new TaskContext();
        context.setCaseId(UUID.randomUUID().toString());

        CaseEvaluationRequest sanitizedRequest = new CaseEvaluationRequest();
        sanitizedRequest.setCtSummary(sanitize(request.getCtSummary()));
        sanitizedRequest.setAdmissionRecord(sanitize(request.getAdmissionRecord()));
        sanitizedRequest.setCourseRecord(sanitize(request.getCourseRecord()));
        sanitizedRequest.setCheckIndicators(sanitize(request.getCheckIndicators()));
        context.setSanitizedRequest(sanitizedRequest);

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

    private String sanitize(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.replaceAll("\\s+", " ").trim();
    }
}
