package com.demo.medicalagent.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CaseChatResponse {
    String caseId;
    String answer;
    String source;
    int turnCount;
}
