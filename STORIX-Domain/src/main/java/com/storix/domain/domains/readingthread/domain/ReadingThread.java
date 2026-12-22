package com.storix.domain.domains.readingthread.domain;

import com.storix.common.model.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 유저 × 작품당 하나. 첫 메모를 쓸 때 만들고 마지막 메모를 지우면 지운다. 있으면 서재에 들어간다
@Entity
@Getter
@Table(
        name = "reading_threads",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_reading_thread_user_works", columnNames = {"user_id", "works_id"})
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReadingThread extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reading_thread_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "works_id", nullable = false)
    private Long worksId;

    // 서재가 공개여도 타래가 비공개면 남은 메모를 못 본다
    @Column(name = "is_public", nullable = false)
    private boolean isPublic;

    private ReadingThread(Long userId, Long worksId, boolean isPublic) {
        this.userId = userId;
        this.worksId = worksId;
        this.isPublic = isPublic;
    }

    public static ReadingThread of(Long userId, Long worksId, boolean isPublic) {
        return new ReadingThread(userId, worksId, isPublic);
    }

    public boolean isOwnedBy(Long userId) {
        return this.userId.equals(userId);
    }

    public void changeVisibility(boolean isPublic) {
        this.isPublic = isPublic;
    }
}
