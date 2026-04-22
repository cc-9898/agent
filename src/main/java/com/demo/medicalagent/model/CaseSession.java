package com.demo.medicalagent.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class CaseSession {
    private TaskContext taskContext;
    private List<ChatTurn> chatHistory = new ArrayList<>();
}
