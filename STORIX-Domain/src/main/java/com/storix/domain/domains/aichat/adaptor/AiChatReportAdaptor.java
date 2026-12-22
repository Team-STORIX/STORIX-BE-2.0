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

    public AiChatReport saveOnce(AiChatReport report) {
        if (aiChatReportRepository.existsReport(report.getUserId(), report.getMessageId(), report.getWorksId())) {
            throw AiChatAlreadyReportedException.EXCEPTION;
        }
        return aiChatReportRepository.save(report);
    }
}
