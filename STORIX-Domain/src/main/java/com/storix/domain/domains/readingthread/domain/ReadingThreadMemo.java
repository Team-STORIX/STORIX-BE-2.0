package com.storix.domain.domains.readingthread.domain;

import com.storix.common.model.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(
        name = "reading_thread_memos",
        uniqueConstraints = @UniqueConstraint(name = "uk_reading_thread_memo_thread_episode",
                columnNames = {"reading_thread_id", "episode"}),
        indexes = {
                // 서재 목록에서 유저의 타래별 마지막 메모 시각을 구한다
                @Index(name = "idx_reading_thread_memo_user_thread",
                        columnList = "user_id, reading_thread_id, created_at")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReadingThreadMemo extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reading_thread_memo_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reading_thread_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reading_thread_memo_thread"))
    private ReadingThread thread;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private int episode;

    @Column(length = 500, nullable = false)
    private String content;

    private ReadingThreadMemo(ReadingThread thread, Long userId, int episode, String content) {
        this.thread = thread;
        this.userId = userId;
        this.episode = episode;
        this.content = content;
    }

    public static ReadingThreadMemo of(ReadingThread thread, Long userId, int episode, String content) {
        return new ReadingThreadMemo(thread, userId, episode, content);
    }

    public boolean isOwnedBy(Long userId) {
        return this.userId.equals(userId);
    }

    public void edit(int episode, String content) {
        this.episode = episode;
        this.content = content;
    }
}
