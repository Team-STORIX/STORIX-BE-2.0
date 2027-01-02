package com.storix.api.domain.aichat.controller.dto;

import com.storix.api.domain.aichat.helper.AiChatOnboardingHelper;
import com.storix.domain.domains.aichat.dto.AiChatSettingInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record AiChatEntryResponse(

        @Schema(description = "온보딩을 볼 차례면 내려준다. null 이면 지난 대화를 불러와 바로 이어 간다", nullable = true)
        AiChatOnboardingResponse onboarding,

        @Schema(description = "예시 질문 칩. 우선순위 순 최대 10개: 개인 최애 장르 · 선호 해시태그 1위 · 전체 공통 8개. "
                + "앞에서부터 최대 5개를 놓고, 2줄을 넘으면 뒤에서부터 뺀다. 누르면 그 문장을 질문으로 보낸다",
                example = "[\"로판 추천해줘\", \"집착남 작품 알려줘\", \"능력여주물 웹소\", \"괴담물 작품\", \"금발여주 작품 찾아줘\"]")
        List<String> exampleQuestions
) {
    public static AiChatEntryResponse of(AiChatSettingInfo setting, boolean adultVerified, List<String> exampleQuestions) {
        AiChatOnboardingResponse onboarding = setting.hasSeenOnboarding(AiChatOnboardingHelper.VERSION)
                ? null
                : new AiChatOnboardingResponse(AiChatOnboardingHelper.VERSION,
                        AiChatOnboardingHelper.steps(adultVerified));
        return new AiChatEntryResponse(onboarding, exampleQuestions);
    }
}
