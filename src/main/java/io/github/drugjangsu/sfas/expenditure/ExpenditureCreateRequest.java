package io.github.drugjangsu.sfas.expenditure;

public record ExpenditureCreateRequest(
        String title,
        ExpenditureCategory category,
        Long amount,
        String reason

) {
}
