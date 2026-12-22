package com.storix.domain.domains.aichat.service;

import com.storix.domain.domains.aichat.adaptor.AiChatAdaptor;
import com.storix.domain.domains.aichat.adaptor.AiChatFeedbackAdaptor;
import com.storix.domain.domains.aichat.adaptor.AiChatMessageAdaptor;
import com.storix.domain.domains.aichat.adaptor.AiChatReportAdaptor;
import com.storix.domain.domains.aichat.domain.AiChatFeedbackValue;
import com.storix.domain.domains.aichat.domain.AiChatReport;
import com.storix.domain.domains.aichat.domain.AiChatReportReason;
import com.storix.domain.domains.aichat.dto.AiChatFeedbackInfo;
import com.storix.domain.domains.aichat.dto.AiChatMessageInfo;
import com.storix.domain.domains.aichat.exception.AiChatAnswerNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AiChatFeedbackService {

    private final AiChatAdaptor aiChatAdaptor;
    private final AiChatMessageAdaptor aiChatMessageAdaptor;
    private final AiChatFeedbackAdaptor aiChatFeedbackAdaptor;
    private final AiChatReportAdaptor aiChatReportAdaptor;

    // 내 대화의 챗봇 답변
    @Transactional(readOnly = true)
    public AiChatMessageInfo findAnswer(Long userId, Long messageId) {
        return aiChatAdaptor.findByUserId(userId)
                .map(chat -> AiChatMessageInfo.from(aiChatMessageAdaptor.findAnswer(chat.getId(), messageId)))
                .orElseThrow(() -> AiChatAnswerNotFoundException.EXCEPTION);
    }

    @Transactional
    public void saveFeedback(Long userId, Long messageId, Long worksId, AiChatFeedbackValue feedback) {
        aiChatFeedbackAdaptor.upsert(userId, messageId, worksId, feedback);
    }

    // 누른 적 없어도 성공으로 본다
    @Transactional
    public void deleteFeedback(Long userId, Long messageId, Long worksId) {
        aiChatFeedbackAdaptor.delete(userId, messageId, worksId);
    }

    @Transactional
    public void report(Long userId, Long messageId, Long worksId, AiChatReportReason reason, String detail) {
        aiChatReportAdaptor.saveOnce(AiChatReport.of(userId, messageId, worksId, reason, detail));
    }

    @Transactional(readOnly = true)
    public List<AiChatFeedbackInfo> findFeedbacks(Long userId, Collection<Long> messageIds) {
        return aiChatFeedbackAdaptor.findAll(userId, messageIds).stream()
                .map(AiChatFeedbackInfo::from)
                .toList();
    }
}
