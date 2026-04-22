package com.demo.medicalagent.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PrivacySanitizationResult {
    CaseEvaluationRequest sanitizedRequest;
    String source;
    boolean fallbackUsed;
    List<String> warnings;
}
