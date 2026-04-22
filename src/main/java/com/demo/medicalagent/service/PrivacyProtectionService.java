package com.demo.medicalagent.service;

import com.demo.medicalagent.config.MedicalAgentProperties;
import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.dto.PrivacySanitizationResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class PrivacyProtectionService {

    private final MedicalAgentProperties properties;
    private final ObjectMapper objectMapper;

    public PrivacySanitizationResult sanitize(CaseEvaluationRequest request) {
        if (properties.getPythonSanitizer().isEnabled() && StringUtils.hasText(properties.getPythonSanitizer().getScriptPath())) {
            try {
                return sanitizeWithPython(request);
            } catch (Exception ex) {
                return localFallback(request, "Python 脱敏脚本调用失败，已回退到本地规则脱敏。");
            }
        }
        return localFallback(request, "当前未配置 Python 脱敏脚本，已使用本地规则脱敏。");
    }

    private PrivacySanitizationResult sanitizeWithPython(CaseEvaluationRequest request) throws Exception {
        Process process = new ProcessBuilder(
                properties.getPythonSanitizer().getCommand(),
                properties.getPythonSanitizer().getScriptPath()
        ).start();

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8))) {
            writer.write(objectMapper.writeValueAsString(request));
        }

        boolean finished = process.waitFor(properties.getPythonSanitizer().getTimeoutSeconds(), TimeUnit.SECONDS);
        if (!finished || process.exitValue() != 0) {
            throw new IllegalStateException("Python sanitizer exited abnormally");
        }

        try (InputStream inputStream = process.getInputStream()) {
            CaseEvaluationRequest sanitized = objectMapper.readValue(inputStream, CaseEvaluationRequest.class);
            return PrivacySanitizationResult.builder()
                    .sanitizedRequest(trimRequest(sanitized))
                    .source("python-script")
                    .fallbackUsed(false)
                    .warnings(List.of())
                    .build();
        }
    }

    private PrivacySanitizationResult localFallback(CaseEvaluationRequest request, String warning) {
        List<String> warnings = new ArrayList<>();
        warnings.add(warning);
        return PrivacySanitizationResult.builder()
                .sanitizedRequest(trimRequest(maskSensitiveData(request)))
                .source("local-regex")
                .fallbackUsed(true)
                .warnings(warnings)
                .build();
    }

    private CaseEvaluationRequest maskSensitiveData(CaseEvaluationRequest request) {
        CaseEvaluationRequest sanitized = new CaseEvaluationRequest();
        sanitized.setCtSummary(mask(request.getCtSummary()));
        sanitized.setAdmissionRecord(mask(request.getAdmissionRecord()));
        sanitized.setCourseRecord(mask(request.getCourseRecord()));
        sanitized.setCheckIndicators(mask(request.getCheckIndicators()));
        return sanitized;
    }

    private CaseEvaluationRequest trimRequest(CaseEvaluationRequest request) {
        CaseEvaluationRequest sanitized = new CaseEvaluationRequest();
        sanitized.setCtSummary(trim(request.getCtSummary()));
        sanitized.setAdmissionRecord(trim(request.getAdmissionRecord()));
        sanitized.setCourseRecord(trim(request.getCourseRecord()));
        sanitized.setCheckIndicators(trim(request.getCheckIndicators()));
        return sanitized;
    }

    private String mask(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        String result = value.replaceAll("\\b1\\d{10}\\b", "[PHONE]");
        result = result.replaceAll("\\b\\d{17}[0-9Xx]\\b", "[IDCARD]");
        result = result.replaceAll("\\b[A-Z]{1,2}\\d{6,}\\b", "[VISIT_NO]");
        return result;
    }

    private String trim(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.replaceAll("\\s+", " ").trim();
    }
}
