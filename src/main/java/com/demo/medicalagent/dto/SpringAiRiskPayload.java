package com.demo.medicalagent.dto;

import java.util.List;
import lombok.Data;

@Data
public class SpringAiRiskPayload {
    private double score;
    private String summary;
    private List<String> advice;
}
