package com.storix.domain.domains.aichat.repository;

import com.storix.domain.domains.aichat.domain.AiChatReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiChatReportRepository extends JpaRepository<AiChatReport, Long> {

    boolean existsByUserIdAndMessageId(Long userId, Long messageId);
}
