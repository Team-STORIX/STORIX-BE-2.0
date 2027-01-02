package com.storix.api.domain.aichat.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

public record AiChatDoneEvent(
        Long messageId,
        String status,
        // 저장된 답변 시각. 지난 대화 API 의 createdAt 과 같은 값
        LocalDateTime createdAt,
        // dev · local 테스터만. 그 외에는 칸 자체가 없다
        @JsonInclude(JsonInclude.Include.NON_NULL) AiChatDoneDebug debug
) {
}
