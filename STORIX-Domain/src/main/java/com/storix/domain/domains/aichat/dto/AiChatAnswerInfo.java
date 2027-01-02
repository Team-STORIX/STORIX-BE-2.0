package com.storix.domain.domains.aichat.dto;

import java.time.LocalDateTime;

public record AiChatAnswerInfo(Long messageId, LocalDateTime createdAt) {
}
