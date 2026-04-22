package com.demo.medicalagent.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MultimodalScoreResult {
    double score;
    String source;
    boolean fallbackUsed;
}
