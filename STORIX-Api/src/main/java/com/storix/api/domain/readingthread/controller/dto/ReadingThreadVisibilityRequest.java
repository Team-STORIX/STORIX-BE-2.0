package com.storix.api.domain.readingthread.controller.dto;

import jakarta.validation.constraints.NotNull;

public record ReadingThreadVisibilityRequest(
        @NotNull(message = "공개 여부를 선택해주세요.")
        Boolean isPublic
) {
}
