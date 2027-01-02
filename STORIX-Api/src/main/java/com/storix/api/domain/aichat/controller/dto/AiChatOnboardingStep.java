package com.storix.api.domain.aichat.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record AiChatOnboardingStep(

        @Schema(description = "GREETING · WORKS_TYPE · WORKS_TYPE_GUIDE · ADULT · ADULT_GUIDE · DONE", example = "WORKS_TYPE")
        String step,

        @Schema(description = "토리 말풍선 문구")
        String message,

        @Schema(description = "선택지. 하나만 고른다. 비어 있으면 말풍선만 보여 준다")
        List<AiChatOnboardingOption> options
) {
    public static AiChatOnboardingStep message(String step, String message) {
        return new AiChatOnboardingStep(step, message, List.of());
    }

    public static AiChatOnboardingStep select(String step, String message, List<AiChatOnboardingOption> options) {
        return new AiChatOnboardingStep(step, message, options);
    }
}
