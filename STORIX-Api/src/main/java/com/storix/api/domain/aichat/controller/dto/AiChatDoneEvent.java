package com.storix.api.domain.aichat.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

public record AiChatDoneEvent(
        Long messageId,
        String status,
        // dev · local 테스터만. 그 외에는 칸 자체가 없다
        @JsonInclude(JsonInclude.Include.NON_NULL) AiChatDoneDebug debug
) {
}
