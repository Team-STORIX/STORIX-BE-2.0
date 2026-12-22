package com.storix.domain.domains.readingthread.repository;

import com.storix.domain.domains.readingthread.domain.ReadingThreadMemo;
import com.storix.domain.domains.readingthread.domain.ReadingThreadMemoLike;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoLikeCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ReadingThreadMemoLikeRepository extends JpaRepository<ReadingThreadMemoLike, Long> {

    long countByMemoId(Long memoId);

    @Query("SELECT new com.storix.domain.domains.readingthread.dto.ReadingThreadMemoLikeCount(l.memo.id, COUNT(l)) " +
            "FROM ReadingThreadMemoLike l " +
            "WHERE l.memo.id IN :memoIds " +
            "GROUP BY l.memo.id")
    List<ReadingThreadMemoLikeCount> countByMemoIds(@Param("memoIds") Collection<Long> memoIds);

    @Query("SELECT l.memo.id FROM ReadingThreadMemoLike l " +
            "WHERE l.userId = :userId AND l.memo.id IN :memoIds")
    List<Long> findLikedMemoIds(@Param("userId") Long userId, @Param("memoIds") Collection<Long> memoIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM ReadingThreadMemoLike l WHERE l.userId = :userId AND l.memo.id = :memoId")
    int deleteLike(@Param("userId") Long userId, @Param("memoId") Long memoId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM ReadingThreadMemoLike l WHERE l.memo = :memo")
    void deleteAllByMemo(@Param("memo") ReadingThreadMemo memo);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM ReadingThreadMemoLike l WHERE l.memo.id IN :memoIds")
    void deleteAllByMemoIds(@Param("memoIds") Collection<Long> memoIds);
}
