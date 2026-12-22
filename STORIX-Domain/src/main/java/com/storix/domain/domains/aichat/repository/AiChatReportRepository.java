package com.storix.domain.domains.aichat.repository;

import com.storix.domain.domains.aichat.domain.AiChatReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AiChatReportRepository extends JpaRepository<AiChatReport, Long> {

    boolean existsByUserIdAndMessageId(Long userId, Long messageId);

    @Modifying(clearAutomatically = true)
    @Query("delete from AiChatReport r where r.userId = :userId")
    int deleteByUserId(@Param("userId") Long userId);
}
