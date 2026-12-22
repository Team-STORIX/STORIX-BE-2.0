package com.storix.api.domain.aichat.controller.dto;

import com.storix.domain.domains.aichat.domain.AiChatFeedbackValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record AiChatFeedbackRequest(

        @NotNull
        @Schema(description = "HELPFUL · NOT_HELPFUL", example = "HELPFUL")
        AiChatFeedbackValue feedback
) {
}
