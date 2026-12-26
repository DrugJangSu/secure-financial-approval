package io.github.drugjangsu.sfas.expenditure;

import jakarta.validation.constraints.*;

public record ExpenditureUpdateRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull ExpenditureCategory category,
        @NotNull @Min(1) @Max(10_000_000_000L) Long amount,
        @NotBlank @Size(max = 1000) String reason
) {
}