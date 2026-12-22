package com.storix.domain.domains.readingthread.repository;

import com.storix.domain.domains.readingthread.domain.ReadingThread;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReadingThreadRepository extends JpaRepository<ReadingThread, Long> {

    Optional<ReadingThread> findByUserIdAndWorksId(Long userId, Long worksId);

    // 회차당 메모 하나를 지키려고 메모 작성 · 수정을 타래 단위로 줄 세운다
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM ReadingThread t WHERE t.id = :threadId")
    Optional<ReadingThread> findByIdForUpdate(@Param("threadId") Long threadId);

    long countByUserId(Long userId);

    long countByWorksId(Long worksId);

    List<ReadingThread> findAllByWorksId(Long worksId);

    // 작품 병합: 같은 유저가 두 작품 모두에 타래를 가진 경우의 drop 쪽 타래
    @Query("SELECT d FROM ReadingThread d " +
            "WHERE d.worksId = :fromWorksId " +
            "AND EXISTS (SELECT 1 FROM ReadingThread k WHERE k.worksId = :toWorksId AND k.userId = d.userId)")
    List<ReadingThread> findDuplicatedThreads(@Param("fromWorksId") Long fromWorksId,
                                              @Param("toWorksId") Long toWorksId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ReadingThread t SET t.worksId = :toWorksId WHERE t.worksId = :fromWorksId")
    int moveWorks(@Param("fromWorksId") Long fromWorksId, @Param("toWorksId") Long toWorksId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ReadingThread t SET t.isPublic = false WHERE t.id = :threadId")
    void makePrivate(@Param("threadId") Long threadId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM ReadingThread t WHERE t.id = :threadId")
    void deleteThread(@Param("threadId") Long threadId);
}
