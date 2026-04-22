package com.demo.medicalagent.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LoraReasoningResult {
    double score;
    String source;
    boolean fallbackUsed;
    String summary;
    List<String> advice;
}
