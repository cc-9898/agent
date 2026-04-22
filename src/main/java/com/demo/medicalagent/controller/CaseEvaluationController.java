package com.demo.medicalagent.controller;

import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.dto.CaseEvaluationResponse;
import com.demo.medicalagent.service.EvaluationWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cases")
@RequiredArgsConstructor
public class CaseEvaluationController {

    private final EvaluationWorkflowService evaluationWorkflowService;

    @PostMapping("/evaluate")
    public CaseEvaluationResponse evaluate(@Valid @RequestBody CaseEvaluationRequest request) {
        return evaluationWorkflowService.evaluate(request);
    }
}
