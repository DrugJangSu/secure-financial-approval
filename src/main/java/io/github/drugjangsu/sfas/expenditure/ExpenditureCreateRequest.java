package io.github.drugjangsu.sfas.expenditure;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ExpenditureCreateRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull ExpenditureCategory category,
        @NotNull @Min(1) @Max(10_000_000_000L) Long amount,
        @NotBlank @Size(max = 1000) String reason
) {
}
