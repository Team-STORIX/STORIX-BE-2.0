package com.storix.api.domain.aichat.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AiChatOnboardingCondition(
        @Schema(description = "앞 단계", example = "ADULT")
        String step,

        @Schema(description = "그 단계에서 고른 value 가 이것일 때만 보여 준다", example = "true")
        String value
) {
}
