package com.storix.api.domain.aichat.controller.dto;

public record AiChatUsage(
        String model,
        int inputTokens,
        int outputTokens,
        int cacheReadTokens,
        int cacheWriteTokens
) {
}
