package com.storix.domain.domains.aichat.domain;

import com.storix.common.model.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(
        name = "ai_chat_feedbacks",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_ai_chat_feedback_user_message_works",
                        columnNames = {"user_id", "ai_chat_message_id", "recommended_works_id"})
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiChatFeedback extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ai_chat_feedback_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "ai_chat_message_id", nullable = false)
    private Long messageId;

    // 답변 기록 그대로라 작품 병합 때 안 옮김
    @Column(name = "recommended_works_id", nullable = false)
    private Long worksId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AiChatFeedbackValue feedback;
}
