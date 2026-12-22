package com.storix.api.domain.aichat.controller.dto;

import com.storix.domain.domains.aichat.domain.AiChatFeedbackValue;
import com.storix.domain.domains.aichat.dto.AiChatFeedbackInfo;

public record AiChatMyFeedback(Long workId, AiChatFeedbackValue feedback) {

    public static AiChatMyFeedback from(AiChatFeedbackInfo info) {
        return new AiChatMyFeedback(info.worksId(), info.feedback());
    }
}
