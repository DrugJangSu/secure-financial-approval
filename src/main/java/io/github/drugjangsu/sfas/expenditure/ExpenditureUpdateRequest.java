package io.github.drugjangsu.sfas.expenditure;

public record ExpenditureUpdateRequest(String title, ExpenditureCategory category, Long amount, String reason) {
}