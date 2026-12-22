package com.storix.domain.domains.aichat.adaptor;

import com.storix.domain.domains.aichat.domain.AiChatReport;
import com.storix.domain.domains.aichat.exception.AiChatAlreadyReportedException;
import com.storix.domain.domains.aichat.repository.AiChatReportRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@DisplayName("[AI 채팅] 답변 신고")
class AiChatReportAdaptorTest {

    private final AiChatReportRepository repository = mock(AiChatReportRepository.class);
    private final AiChatReportAdaptor adaptor = new AiChatReportAdaptor(repository);

    @Test
    @DisplayName("처음 신고하면 저장한다")
    void saveFirstReport() {
        AiChatReport report = AiChatReport.of(1L, 100L);

        adaptor.saveOnce(report);

        verify(repository).saveAndFlush(report);
    }

    @Test
    @DisplayName("동시에 신고해 유니크 키가 막아도 중복 신고로 거절한다")
    void rejectConcurrentDuplicate() {
        AiChatReport report = AiChatReport.of(1L, 100L);
        given(repository.saveAndFlush(report)).willThrow(new DataIntegrityViolationException("uk_ai_chat_report_user_message"));

        assertThatThrownBy(() -> adaptor.saveOnce(report)).isSameAs(AiChatAlreadyReportedException.EXCEPTION);
    }

    @Test
    @DisplayName("같은 답변을 다시 신고하면 거절한다")
    void rejectDuplicate() {
        given(repository.existsByUserIdAndMessageId(1L, 100L)).willReturn(true);

        assertThatThrownBy(() -> adaptor.saveOnce(AiChatReport.of(1L, 100L)))
                .isSameAs(AiChatAlreadyReportedException.EXCEPTION);
        verify(repository, never()).saveAndFlush(any());
    }
}
