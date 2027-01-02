package com.storix.api.domain.aichat.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AiChatOnboardingOption(
        @Schema(description = "고른 값", example = "WEBTOON")
        String value,

        @Schema(description = "버튼 문구. 고르면 사용자 말풍선으로 남긴다", example = "웹툰")
        String label,

        @Schema(description = "고른 뒤 토리 답. 없으면 바로 다음 단계", example = "좋다삐- 앞으로 웹툰 위주로 추천하겠다삐-", nullable = true)
        String reply,

        @Schema(description = "reply 아래 보여 줄 설정 안내 이미지. WORKS_TYPE_SETTING · ADULT_SETTING", example = "WORKS_TYPE_SETTING", nullable = true)
        String imageKey,

        @Schema(description = "ADULT_VERIFICATION 이면 성인 인증 모달을 띄우고, 인증이 끝난 뒤에 reply 를 보여 준다. 인증이 안 되면 선택지를 다시 보여 준다",
                example = "ADULT_VERIFICATION", nullable = true)
        String action
) {
    public static AiChatOnboardingOption of(String value, String label) {
        return new AiChatOnboardingOption(value, label, null, null, null);
    }

    public static AiChatOnboardingOption withReply(String value, String label, String reply) {
        return new AiChatOnboardingOption(value, label, reply, null, null);
    }

    public static AiChatOnboardingOption withImage(String value, String label, String reply, String imageKey) {
        return new AiChatOnboardingOption(value, label, reply, imageKey, null);
    }

    public static AiChatOnboardingOption adultVerification(String value, String label, String reply) {
        return new AiChatOnboardingOption(value, label, reply, null, "ADULT_VERIFICATION");
    }
}
