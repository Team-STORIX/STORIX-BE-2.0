package com.storix.domain.domains.aichat.repository;

import com.storix.domain.domains.aichat.domain.AiChatFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AiChatFeedbackRepository extends JpaRepository<AiChatFeedback, Long> {

    // 다시 누르면 값만 바꾼다. 유니크 키라 연달아 눌러도 한 행
    @Modifying
    @Query(value = """
            INSERT INTO ai_chat_feedbacks (user_id, ai_chat_message_id, recommended_works_id, feedback, created_at, updated_at)
            VALUES (:userId, :messageId, :worksId, :feedback, NOW(6), NOW(6))
            ON DUPLICATE KEY UPDATE feedback = VALUES(feedback), updated_at = NOW(6)
            """, nativeQuery = true)
    void upsert(@Param("userId") Long userId, @Param("messageId") Long messageId,
                @Param("worksId") Long worksId, @Param("feedback") String feedback);

    @Modifying(clearAutomatically = true)
    @Query("delete from AiChatFeedback f where f.userId = :userId and f.messageId = :messageId and f.worksId = :worksId")
    int delete(@Param("userId") Long userId, @Param("messageId") Long messageId, @Param("worksId") Long worksId);

    List<AiChatFeedback> findByUserIdAndMessageIdIn(Long userId, Collection<Long> messageIds);

    @Modifying(clearAutomatically = true)
    @Query("delete from AiChatFeedback f where f.userId = :userId")
    int deleteByUserId(@Param("userId") Long userId);
}
