package io.github.drugjangsu.sfas.approval;

import java.time.LocalDateTime;

public record DecisionResponse(
        ApprovalStep step,
        DecisionResult decision,
        Long deciderId,
        String comment,
        LocalDateTime decidedAt) {

    public static DecisionResponse from(ApprovalDecision decision) {
        return new DecisionResponse(
                decision.getStep(),
                decision.getDecision(),
                decision.getDecider().getId(),
                decision.getComment(),
                decision.getDecidedAt());
    }
}