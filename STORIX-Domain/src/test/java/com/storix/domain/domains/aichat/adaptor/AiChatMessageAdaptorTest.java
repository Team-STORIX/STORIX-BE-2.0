package com.storix.domain.domains.aichat.adaptor;

import com.storix.domain.domains.aichat.domain.AiChatAnswerStatus;
import com.storix.domain.domains.aichat.domain.AiChatMessage;
import com.storix.domain.domains.aichat.domain.AiChatMessageRole;
import com.storix.domain.domains.aichat.exception.AiChatAnswerNotFoundException;
import com.storix.domain.domains.aichat.repository.AiChatMessageRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@DisplayName("[AI 채팅] 피드백할 답변 찾기")
class AiChatMessageAdaptorTest {

    private final AiChatMessageRepository repository = mock(AiChatMessageRepository.class);
    private final AiChatMessageAdaptor adaptor = new AiChatMessageAdaptor(repository);

    private void stored(AiChatMessage message) {
        ReflectionTestUtils.setField(message, "id", 100L);
        given(repository.findById(100L)).willReturn(Optional.of(message));
    }

    @Test
    @DisplayName("내 대화방의 챗봇 답변이면 돌려준다")
    void findOwnAnswer() {
        stored(AiChatMessage.answer(10L, "이거요", AiChatAnswerStatus.OK, "[]", "v1"));

        assertThat(adaptor.findAnswer(10L, 100L).getRole()).isEqualTo(AiChatMessageRole.CHATBOT);
    }

    @Test
    @DisplayName("다른 사람 대화방 답변은 없는 것으로 본다")
    void rejectOtherChat() {
        stored(AiChatMessage.answer(11L, "이거요", AiChatAnswerStatus.OK, "[]", "v1"));

        assertThatThrownBy(() -> adaptor.findAnswer(10L, 100L)).isSameAs(AiChatAnswerNotFoundException.EXCEPTION);
    }

    @Test
    @DisplayName("질문 · 온보딩 메시지는 없는 것으로 본다")
    void rejectQuestionAndOnboarding() {
        stored(AiChatMessage.question(10L, "로판"));
        assertThatThrownBy(() -> adaptor.findAnswer(10L, 100L)).isSameAs(AiChatAnswerNotFoundException.EXCEPTION);

        stored(AiChatMessage.onboarding(10L, AiChatMessageRole.CHATBOT, "안녕하세요"));
        assertThatThrownBy(() -> adaptor.findAnswer(10L, 100L)).isSameAs(AiChatAnswerNotFoundException.EXCEPTION);
    }
}
