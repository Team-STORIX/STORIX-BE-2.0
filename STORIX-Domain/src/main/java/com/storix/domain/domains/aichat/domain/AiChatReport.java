package com.storix.domain.domains.aichat.domain;

import com.storix.common.model.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(
        name = "ai_chat_reports",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_ai_chat_report_user_message", columnNames = {"user_id", "ai_chat_message_id"})
        },
        indexes = {
                @Index(name = "idx_ai_chat_report_message", columnList = "ai_chat_message_id")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiChatReport extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ai_chat_report_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "ai_chat_message_id", nullable = false)
    private Long messageId;

    private AiChatReport(Long userId, Long messageId) {
        this.userId = userId;
        this.messageId = messageId;
    }

    public static AiChatReport of(Long userId, Long messageId) {
        return new AiChatReport(userId, messageId);
    }
}
