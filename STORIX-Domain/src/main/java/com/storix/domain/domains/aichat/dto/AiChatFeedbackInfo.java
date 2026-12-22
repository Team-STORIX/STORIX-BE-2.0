package com.storix.domain.domains.aichat.dto;

import com.storix.domain.domains.aichat.domain.AiChatFeedback;
import com.storix.domain.domains.aichat.domain.AiChatFeedbackValue;

public record AiChatFeedbackInfo(Long messageId, Long worksId, AiChatFeedbackValue feedback) {

    public static AiChatFeedbackInfo from(AiChatFeedback feedback) {
        return new AiChatFeedbackInfo(feedback.getMessageId(), feedback.getWorksId(), feedback.getFeedback());
    }
}
