package com.rebootchan.dto;

import com.rebootchan.domain.ModerationAction;

import java.util.ArrayList;
import java.util.List;

public class ModerationDecision {

    private ModerationAction action = ModerationAction.ALLOW;
    private final List<String> reasons = new ArrayList<>();
    private int severity;

    public ModerationAction getAction() {
        return action;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public int getSeverity() {
        return severity;
    }

    public void add(ModerationAction candidate, String reason, int candidateSeverity) {
        if (candidate.strongerThan(action)) {
            action = candidate;
        }
        if (reason != null && !reason.isBlank()) {
            reasons.add(reason);
        }
        severity = Math.max(severity, candidateSeverity);
    }

    public String reasonText() {
        if (reasons.isEmpty()) {
            return "Allowed by AutoMod.";
        }
        return String.join("; ", reasons);
    }
}
