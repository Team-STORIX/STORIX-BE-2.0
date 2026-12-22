package com.storix.domain.domains.aichat.domain;

import com.storix.common.model.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 답변 신고. worksId 가 없으면 답변 전체 신고
@Entity
@Getter
@Table(
        name = "ai_chat_reports",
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

    // 답변 works_json 에 실린 작품 ID 그대로. works_json 처럼 작품 병합 때 옮기지 않는다
    @Column(name = "recommended_works_id")
    private Long worksId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AiChatReportReason reason;

    @Column(length = 500)
    private String detail;

    private AiChatReport(Long userId, Long messageId, Long worksId, AiChatReportReason reason, String detail) {
        this.userId = userId;
        this.messageId = messageId;
        this.worksId = worksId;
        this.reason = reason;
        this.detail = detail;
    }

    public static AiChatReport of(Long userId, Long messageId, Long worksId, AiChatReportReason reason, String detail) {
        return new AiChatReport(userId, messageId, worksId, reason, detail);
    }
}
