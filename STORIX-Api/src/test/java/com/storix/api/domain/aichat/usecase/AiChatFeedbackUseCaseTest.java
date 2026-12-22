package com.storix.api.domain.aichat.usecase;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.storix.api.domain.aichat.controller.dto.AiChatFeedbackRequest;
import com.storix.api.domain.aichat.controller.dto.AiChatReportRequest;
import com.storix.api.domain.aichat.helper.AiChatWorksJsonHelper;
import com.storix.domain.domains.aichat.domain.AiChatAnswerStatus;
import com.storix.domain.domains.aichat.domain.AiChatFeedbackValue;
import com.storix.domain.domains.aichat.domain.AiChatMessageRole;
import com.storix.domain.domains.aichat.domain.AiChatMessageType;
import com.storix.domain.domains.aichat.domain.AiChatReportReason;
import com.storix.domain.domains.aichat.dto.AiChatMessageInfo;
import com.storix.domain.domains.aichat.exception.AiChatWorksNotInAnswerException;
import com.storix.domain.domains.aichat.service.AiChatFeedbackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@DisplayName("[AI 채팅] 결과 피드백 · 신고")
class AiChatFeedbackUseCaseTest {

    private static final AiChatMessageInfo ANSWER = new AiChatMessageInfo(100L, AiChatMessageRole.CHATBOT,
            AiChatMessageType.TEXT, "이거요", AiChatAnswerStatus.OK,
            "[{\"rank\":1,\"workId\":5,\"reason\":\"이유\",\"matchedClues\":[]}]", null);

    private final AiChatFeedbackService service = mock(AiChatFeedbackService.class);
    private final AiChatFeedbackUseCase useCase = new AiChatFeedbackUseCase(service,
            new AiChatWorksJsonHelper(new ObjectMapper()));

    @BeforeEach
    void answer() {
        given(service.findAnswer(1L, 100L)).willReturn(ANSWER);
    }

    @Test
    @DisplayName("답변에 실린 작품이면 피드백을 저장한다")
    void saveFeedback() {
        useCase.saveFeedback(1L, 100L, 5L, new AiChatFeedbackRequest(AiChatFeedbackValue.HELPFUL));

        verify(service).saveFeedback(1L, 100L, 5L, AiChatFeedbackValue.HELPFUL);
    }

    @Test
    @DisplayName("답변에 없는 작품은 피드백을 거절한다")
    void rejectWorkNotInAnswer() {
        assertThatThrownBy(() -> useCase.saveFeedback(1L, 100L, 9L, new AiChatFeedbackRequest(AiChatFeedbackValue.NOT_HELPFUL)))
                .isSameAs(AiChatWorksNotInAnswerException.EXCEPTION);
        verify(service, never()).saveFeedback(any(), any(), any(), any());
    }

    @Test
    @DisplayName("작품 없이 신고하면 답변 전체 신고로 저장한다")
    void reportWholeAnswer() {
        useCase.report(1L, 100L, new AiChatReportRequest(null, AiChatReportReason.INAPPROPRIATE, "이상해요"));

        verify(service).report(1L, 100L, null, AiChatReportReason.INAPPROPRIATE, "이상해요");
    }

    @Test
    @DisplayName("답변에 없는 작품 카드는 신고를 거절한다")
    void rejectReportOfOtherWork() {
        assertThatThrownBy(() -> useCase.report(1L, 100L, new AiChatReportRequest(9L, AiChatReportReason.ETC, null)))
                .isSameAs(AiChatWorksNotInAnswerException.EXCEPTION);
        verify(service, never()).report(any(), any(), any(), any(), any());
    }
}
