package com.demo.medicalagent.service;

import com.demo.medicalagent.model.CaseSession;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class CaseSessionStore {

    private final Map<String, CaseSession> sessions = new ConcurrentHashMap<>();

    public void save(CaseSession session) {
        sessions.put(session.getTaskContext().getCaseId(), session);
    }

    public Optional<CaseSession> find(String caseId) {
        return Optional.ofNullable(sessions.get(caseId));
    }
}
