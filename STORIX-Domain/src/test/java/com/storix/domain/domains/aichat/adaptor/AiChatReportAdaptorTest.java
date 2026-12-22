package com.storix.domain.domains.aichat.adaptor;

import com.storix.domain.domains.aichat.domain.AiChatReport;
import com.storix.domain.domains.aichat.exception.AiChatAlreadyReportedException;
import com.storix.domain.domains.aichat.repository.AiChatReportRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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

        verify(repository).save(report);
    }

    @Test
    @DisplayName("같은 답변을 다시 신고하면 거절한다")
    void rejectDuplicate() {
        given(repository.existsByUserIdAndMessageId(1L, 100L)).willReturn(true);

        assertThatThrownBy(() -> adaptor.saveOnce(AiChatReport.of(1L, 100L)))
                .isSameAs(AiChatAlreadyReportedException.EXCEPTION);
        verify(repository, never()).save(any());
    }
}
