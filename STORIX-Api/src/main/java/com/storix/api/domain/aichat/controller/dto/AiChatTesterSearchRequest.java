package com.storix.api.domain.aichat.controller.dto;

import com.storix.infrastructure.external.aichat.dto.AiServerChatContext;
import com.storix.infrastructure.external.aichat.dto.AiServerSearchPolicy;
import com.storix.infrastructure.external.aichat.dto.AiServerSearchRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// AI 서버 검색 요청에서 질문 · policy · context 만 받는다. 계정 설정 · 서재 · 대화로 덮지 않는다
public record AiChatTesterSearchRequest(
        @NotBlank String question,
        @NotNull AiServerSearchPolicy policy,
        @NotNull AiServerChatContext context
) {
    // 저장하지 않으니 chatId 는 0, messageId 는 AI 로그 키로만 쓰는 임시 값
    public AiServerSearchRequest toAiServerRequest(Long userId, Long messageId) {
        return new AiServerSearchRequest(0L, messageId, userId, question, policy, context);
    }
}
