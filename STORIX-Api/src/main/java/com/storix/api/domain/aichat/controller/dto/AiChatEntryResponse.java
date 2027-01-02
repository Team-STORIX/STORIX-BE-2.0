package com.storix.api.domain.aichat.controller.dto;

import com.storix.api.domain.aichat.helper.AiChatOnboardingHelper;
import com.storix.domain.domains.aichat.dto.AiChatSettingInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record AiChatEntryResponse(

        @Schema(description = "온보딩을 볼 차례면 내려준다. null 이면 지난 대화를 불러와 바로 이어 간다", nullable = true)
        AiChatOnboardingResponse onboarding,

        @Schema(description = "예시 질문 칩. 선호 장르 · 취향 태그로 만들고 우선순위 순으로 최대 8개. "
                + "앞에서부터 2줄에 들어가는 만큼(최대 5개)만 그리고, 누르면 그 문장을 질문으로 보낸다",
                example = "[\"로판 추천해줘\", \"회귀물 추천해줘\", \"능력녀 나오는 작품\", \"힐링 작품 추천\", \"무협 추천해줘\"]")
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
