package io.github.drugjangsu.sfas.approval;

import jakarta.validation.constraints.Size;

public record ApproveRequest(
        @Size(max = 500) String comment
) {
}