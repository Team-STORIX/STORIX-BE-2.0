package com.storix.api.domain.aichat.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record AiChatOnboardingStep(

        @Schema(description = "GREETING · WORKS_TYPE · WORKS_TYPE_GUIDE · ADULT · ADULT_VERIFICATION · ADULT_GUIDE · DONE", example = "WORKS_TYPE")
        String step,

        @Schema(description = "토리 말풍선 문구. 바로 앞에서 고른 선택지에 reply 가 있으면(이미지 없이) 그 말풍선에 줄을 바꿔 이어 붙인다. null 이면 선택지만 보여 준다",
                nullable = true)
        String message,

        @Schema(description = "선택지. 하나만 고른다. 비어 있으면 말풍선만 보여 준다")
        List<AiChatOnboardingOption> options,

        @Schema(description = "이 단계를 보여 줄 조건. null 이면 항상 보여 준다", nullable = true)
        AiChatOnboardingCondition showIf
) {
    public static AiChatOnboardingStep message(String step, String message) {
        return new AiChatOnboardingStep(step, message, List.of(), null);
    }

    public static AiChatOnboardingStep select(String step, String message, List<AiChatOnboardingOption> options) {
        return new AiChatOnboardingStep(step, message, options, null);
    }

    public static AiChatOnboardingStep selectIf(String step, AiChatOnboardingCondition showIf, List<AiChatOnboardingOption> options) {
        return new AiChatOnboardingStep(step, null, options, showIf);
    }
}
