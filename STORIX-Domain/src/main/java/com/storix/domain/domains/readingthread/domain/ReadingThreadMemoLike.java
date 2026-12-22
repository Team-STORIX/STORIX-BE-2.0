package com.storix.domain.domains.readingthread.domain;

import com.storix.common.model.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(
        name = "reading_thread_memo_likes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_reading_thread_memo_like_user_memo",
                        columnNames = {"user_id", "reading_thread_memo_id"})
        },
        indexes = {
                @Index(name = "idx_reading_thread_memo_like_memo", columnList = "reading_thread_memo_id")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReadingThreadMemoLike extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reading_thread_memo_like_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reading_thread_memo_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reading_thread_memo_like_memo"))
    private ReadingThreadMemo memo;

    private ReadingThreadMemoLike(Long userId, ReadingThreadMemo memo) {
        this.userId = userId;
        this.memo = memo;
    }

    public static ReadingThreadMemoLike of(Long userId, ReadingThreadMemo memo) {
        return new ReadingThreadMemoLike(userId, memo);
    }
}
