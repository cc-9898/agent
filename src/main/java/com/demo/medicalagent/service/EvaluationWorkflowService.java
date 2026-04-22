package com.demo.medicalagent.service;

import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.dto.CaseEvaluationResponse;
import com.demo.medicalagent.model.CaseSession;
import com.demo.medicalagent.model.TaskContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EvaluationWorkflowService {

    private final InputGovernanceAgent inputGovernanceAgent;
    private final ScoringAgent scoringAgent;
    private final ReviewAgent reviewAgent;
    private final InterventionAgent interventionAgent;
    private final CaseSessionStore caseSessionStore;

    public CaseEvaluationResponse evaluate(CaseEvaluationRequest request) {
        TaskContext context = inputGovernanceAgent.prepare(request);
        scoringAgent.score(context);
        reviewAgent.review(context);
        CaseSession session = new CaseSession();
        session.setTaskContext(context);
        caseSessionStore.save(session);
        return interventionAgent.buildResponse(context);
    }
}
