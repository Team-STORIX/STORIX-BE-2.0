package com.storix.api.domain.aichat.controller.dto;

import java.util.List;

public record AiChatWorksDebug(List<Long> candidateWorkIds, List<Long> rawRecommendedWorkIds) {

    public static final AiChatWorksDebug EMPTY = new AiChatWorksDebug(List.of(), List.of());
}
