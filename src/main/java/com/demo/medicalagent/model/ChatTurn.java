package com.demo.medicalagent.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatTurn {
    private String role;
    private String content;
}
