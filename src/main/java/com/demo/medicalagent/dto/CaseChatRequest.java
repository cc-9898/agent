package com.demo.medicalagent.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CaseChatRequest {

    @NotBlank(message = "message is required")
    private String message;
}
