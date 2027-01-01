package io.github.drugjangsu.sfas.expenditure;

import io.github.drugjangsu.sfas.approval.DecisionResponse;

import java.time.LocalDateTime;
import java.util.List;

public record ExpenditureDetailResponse(
        Long id,
        Long requesterId,
        String title,
        ExpenditureCategory category,
        long amount,
        String reason,
        RequestStatus status,
        LocalDateTime submittedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<DecisionResponse> decisions) {

    public static ExpenditureDetailResponse of(ExpenditureRequest request,
                                               List<DecisionResponse> decisions) {
        return new ExpenditureDetailResponse(
                request.getId(),
                request.getRequester().getId(),
                request.getTitle(),
                request.getCategory(),
                request.getAmount(),
                request.getReason(),
                request.getStatus(),
                request.getSubmittedAt(),
                request.getCreatedAt(),
                request.getUpdatedAt(),
                decisions);
    }
}