package com.storix.api.domain.aichat.controller.dto;

import java.util.List;

public record AiChatErrorDebug(List<AiChatUsage> usage) {

    public static final AiChatErrorDebug EMPTY = new AiChatErrorDebug(List.of());
}
