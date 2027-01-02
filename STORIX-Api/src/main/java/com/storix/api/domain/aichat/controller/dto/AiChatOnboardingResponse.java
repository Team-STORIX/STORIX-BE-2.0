package com.storix.api.domain.aichat.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record AiChatOnboardingResponse(

        @Schema(description = "온보딩 문구 버전. 참고용이라 저장 때 보내지 않는다", example = "3")
        int version,

        @Schema(description = "순서대로 보여 줄 단계")
        List<AiChatOnboardingStep> steps
) {
}
