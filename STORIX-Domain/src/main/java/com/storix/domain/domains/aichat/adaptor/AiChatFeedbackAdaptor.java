package com.storix.domain.domains.aichat.adaptor;

import com.storix.domain.domains.aichat.domain.AiChatFeedback;
import com.storix.domain.domains.aichat.domain.AiChatFeedbackValue;
import com.storix.domain.domains.aichat.repository.AiChatFeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AiChatFeedbackAdaptor {

    private final AiChatFeedbackRepository aiChatFeedbackRepository;

    public void upsert(Long userId, Long messageId, Long worksId, AiChatFeedbackValue feedback) {
        aiChatFeedbackRepository.upsert(userId, messageId, worksId, feedback.name());
    }

    public int delete(Long userId, Long messageId, Long worksId) {
        return aiChatFeedbackRepository.delete(userId, messageId, worksId);
    }

    public List<AiChatFeedback> findAll(Long userId, Collection<Long> messageIds) {
        if (messageIds.isEmpty()) {
            return List.of();
        }
        return aiChatFeedbackRepository.findByUserIdAndMessageIdIn(userId, messageIds);
    }

    public int deleteByUserId(Long userId) {
        return aiChatFeedbackRepository.deleteByUserId(userId);
    }
}
