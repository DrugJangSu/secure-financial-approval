package io.github.drugjangsu.sfas.expenditure;

import java.time.LocalDateTime;

public record ExpenditureResponse(
        Long id,
        Long requesterId,
        String title,
        ExpenditureCategory category,
        long amount,
        String reason,
        RequestStatus status,
        LocalDateTime submittedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static ExpenditureResponse from (ExpenditureRequest request) {
        return new ExpenditureResponse(
                request.getId(),
                request.getRequester().getId(),
                request.getTitle(),
                request.getCategory(),
                request.getAmount(),
                request.getReason(),
                request.getStatus(),
                request.getSubmittedAt(),
                request.getCreatedAt(),
                request.getUpdatedAt());
    }
}
