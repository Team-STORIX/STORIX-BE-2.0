package com.storix.domain.domains.aichat.adaptor;

import com.storix.domain.domains.aichat.domain.AiChatReport;
import com.storix.domain.domains.aichat.exception.AiChatAlreadyReportedException;
import com.storix.domain.domains.aichat.repository.AiChatReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AiChatReportAdaptor {

    private final AiChatReportRepository aiChatReportRepository;

    // 같은 답변 · 작품은 한 번만 신고
    public AiChatReport saveOnce(AiChatReport report) {
        if (aiChatReportRepository.existsReport(report.getUserId(), report.getMessageId(), report.getWorksId())) {
            throw AiChatAlreadyReportedException.EXCEPTION;
        }
        return aiChatReportRepository.save(report);
    }
}
