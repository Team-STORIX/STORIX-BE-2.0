package com.storix.domain.domains.aichat.repository;

import com.storix.domain.domains.aichat.domain.AiChatReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AiChatReportRepository extends JpaRepository<AiChatReport, Long> {

    @Query("""
            select count(r) > 0 from AiChatReport r
            where r.userId = :userId and r.messageId = :messageId
              and ((:worksId is null and r.worksId is null) or r.worksId = :worksId)
            """)
    boolean existsReport(@Param("userId") Long userId, @Param("messageId") Long messageId,
                         @Param("worksId") Long worksId);
}
