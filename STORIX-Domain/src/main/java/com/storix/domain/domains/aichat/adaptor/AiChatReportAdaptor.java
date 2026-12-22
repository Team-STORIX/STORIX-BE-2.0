package com.storix.domain.domains.aichat.adaptor;

import com.storix.domain.domains.aichat.domain.AiChatReport;
import com.storix.domain.domains.aichat.exception.AiChatAlreadyReportedException;
import com.storix.domain.domains.aichat.repository.AiChatReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AiChatReportAdaptor {

    private final AiChatReportRepository aiChatReportRepository;

    public AiChatReport saveOnce(AiChatReport report) {
        if (aiChatReportRepository.existsByUserIdAndMessageId(report.getUserId(), report.getMessageId())) {
            throw AiChatAlreadyReportedException.EXCEPTION;
        }
        try {
            return aiChatReportRepository.saveAndFlush(report);
        } catch (DataIntegrityViolationException e) {
            // 동시 신고
            throw AiChatAlreadyReportedException.EXCEPTION;
        }
    }

    public int deleteByUserId(Long userId) {
        return aiChatReportRepository.deleteByUserId(userId);
    }
}
