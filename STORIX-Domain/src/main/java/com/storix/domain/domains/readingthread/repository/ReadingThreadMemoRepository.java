package com.storix.domain.domains.readingthread.repository;

import com.storix.domain.domains.readingthread.domain.ReadingThread;
import com.storix.domain.domains.readingthread.domain.ReadingThreadMemo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStatsByThread;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ReadingThreadMemoRepository extends JpaRepository<ReadingThreadMemo, Long> {

    Slice<ReadingThreadMemo> findByThreadIdOrderByEpisodeAsc(Long threadId, Pageable pageable);

    @Query("SELECT new com.storix.domain.domains.readingthread.dto.ReadingThreadStats(COUNT(m), MAX(m.episode)) " +
            "FROM ReadingThreadMemo m " +
            "WHERE m.thread.id = :threadId")
    ReadingThreadStats findStatsByThreadId(@Param("threadId") Long threadId);

    @Query("SELECT new com.storix.domain.domains.readingthread.dto.ReadingThreadStatsByThread(m.thread.id, COUNT(m), MAX(m.episode)) " +
            "FROM ReadingThreadMemo m " +
            "WHERE m.thread.id IN :threadIds " +
            "GROUP BY m.thread.id")
    List<ReadingThreadStatsByThread> findStatsByThreadIds(@Param("threadIds") Collection<Long> threadIds);

    // 수정할 때는 자기 자신을 뺀다
    @Query("SELECT COUNT(m) > 0 FROM ReadingThreadMemo m " +
            "WHERE m.thread.id = :threadId AND m.episode = :episode " +
            "AND (:excludeMemoId IS NULL OR m.id <> :excludeMemoId)")
    boolean existsEpisode(@Param("threadId") Long threadId,
                          @Param("episode") int episode,
                          @Param("excludeMemoId") Long excludeMemoId);

    // 작품 병합 때 keep 타래에 이미 있는 회차의 drop 쪽 메모
    @Query("SELECT d.id FROM ReadingThreadMemo d " +
            "WHERE d.thread = :drop " +
            "AND d.episode IN (SELECT k.episode FROM ReadingThreadMemo k WHERE k.thread = :keep)")
    List<Long> findTakenEpisodeMemoIds(@Param("drop") ReadingThread drop, @Param("keep") ReadingThread keep);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM ReadingThreadMemo m WHERE m.id IN :memoIds")
    void deleteAllByIds(@Param("memoIds") Collection<Long> memoIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ReadingThreadMemo m SET m.thread = :toThread WHERE m.thread = :fromThread")
    int moveThread(@Param("fromThread") ReadingThread fromThread, @Param("toThread") ReadingThread toThread);
}
