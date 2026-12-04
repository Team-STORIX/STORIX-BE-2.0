package com.storix.api.domain.aichat.controller.dto;

import java.util.List;

public record AiChatDoneDebug(long elapsedMs, List<AiChatUsage> usage) {

    public static final AiChatDoneDebug EMPTY = new AiChatDoneDebug(0L, List.of());
}
