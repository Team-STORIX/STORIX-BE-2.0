package com.storix.api.domain.aichat.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AiChatOnboardingOption(
        @Schema(description = "설정 저장 때 보낼 값", example = "WEBTOON")
        String value,

        @Schema(description = "버튼 문구. 고르면 사용자 말풍선으로 남긴다", example = "웹툰")
        String label,

        @Schema(description = "고른 뒤 토리 말풍선. 없으면 바로 다음 단계", example = "좋다삐- 앞으로 웹툰 위주로 추천하겠다삐-", nullable = true)
        String reply,

        @Schema(description = "reply 아래 보여 줄 설정 안내 이미지. WORKS_TYPE_SETTING · ADULT_SETTING", example = "WORKS_TYPE_SETTING", nullable = true)
        String imageKey,

        @Schema(description = "값이 있으면 성인 인증 전 사용자다. reply 대신 이 문구와 성인 인증 모달을 띄우고, 인증되면 reply 를 보여 준다. 인증이 안 되면 adultEnabled 를 false 로 저장한다",
                example = "19금 작품 추천을 받으려면 성인 인증이 필요하다삐-", nullable = true)
        String verificationReply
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

    public static AiChatOnboardingOption needsVerification(String value, String label, String reply,
                                                           String verificationReply) {
        return new AiChatOnboardingOption(value, label, reply, null, verificationReply);
    }
}
