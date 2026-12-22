package com.storix.api.domain.aichat.controller.dto;

import com.storix.domain.domains.aichat.domain.AiChatReportReason;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AiChatReportRequest(
        @Schema(description = "카드 신고면 작품 ID. 비우면 답변 전체 신고", example = "15686", nullable = true)
        Long workId,
        @NotNull
        @Schema(description = "WRONG_INFO(정보가 틀려요) · IRRELEVANT(질문과 상관없어요) · INAPPROPRIATE(부적절해요) · ETC(기타). 문구는 기획 확인 전 임시",
                example = "WRONG_INFO")
        AiChatReportReason reason,
        @Size(max = 500)
        @Schema(description = "자유 입력. 500자까지", nullable = true)
        String detail
) {
}
