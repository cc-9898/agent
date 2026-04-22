package com.demo.medicalagent.controller;

import com.demo.medicalagent.dto.CaseChatRequest;
import com.demo.medicalagent.dto.CaseChatResponse;
import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.dto.CaseEvaluationResponse;
import com.demo.medicalagent.service.CaseChatService;
import com.demo.medicalagent.service.EvaluationWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/v1/cases")
@RequiredArgsConstructor
public class CaseEvaluationController {

    private final EvaluationWorkflowService evaluationWorkflowService;
    private final CaseChatService caseChatService;

    @PostMapping("/evaluate")
    public CaseEvaluationResponse evaluate(@Valid @RequestBody CaseEvaluationRequest request) {
        return evaluationWorkflowService.evaluate(request);
    }

    @PostMapping("/{caseId}/chat")
    public CaseChatResponse chat(@PathVariable String caseId, @Valid @RequestBody CaseChatRequest request) {
        return caseChatService.chat(caseId, request.getMessage());
    }
}
