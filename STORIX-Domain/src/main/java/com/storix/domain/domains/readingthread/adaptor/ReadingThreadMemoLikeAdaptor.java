package com.storix.domain.domains.readingthread.adaptor;

import com.storix.domain.domains.readingthread.domain.ReadingThreadMemo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoLikeCount;
import com.storix.domain.domains.readingthread.repository.ReadingThreadMemoLikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ReadingThreadMemoLikeAdaptor {

    private final ReadingThreadMemoLikeRepository readingThreadMemoLikeRepository;

    // 지운 게 있으면 true
    public boolean unlike(Long userId, Long memoId) {
        return readingThreadMemoLikeRepository.deleteLike(userId, memoId) > 0;
    }

    public void like(Long userId, ReadingThreadMemo memo) {
        readingThreadMemoLikeRepository.insertLike(userId, memo.getId(), LocalDateTime.now());
    }

    public long countByMemo(Long memoId) {
        return readingThreadMemoLikeRepository.countByMemoId(memoId);
    }

    // 좋아요가 없는 메모는 결과에 없다
    public List<ReadingThreadMemoLikeCount> countByMemos(Collection<Long> memoIds) {
        if (memoIds.isEmpty()) {
            return List.of();
        }
        return readingThreadMemoLikeRepository.countByMemoIds(memoIds);
    }

    public Set<Long> findLikedMemoIds(Long userId, Collection<Long> memoIds) {
        if (memoIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(readingThreadMemoLikeRepository.findLikedMemoIds(userId, memoIds));
    }

    public void deleteAllByMemo(ReadingThreadMemo memo) {
        readingThreadMemoLikeRepository.deleteAllByMemo(memo);
    }
}
