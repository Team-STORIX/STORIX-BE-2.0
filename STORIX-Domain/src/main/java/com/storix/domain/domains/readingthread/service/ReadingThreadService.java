package com.storix.domain.domains.readingthread.service;

import com.storix.domain.domains.readingthread.adaptor.ReadingThreadAdaptor;
import com.storix.domain.domains.readingthread.adaptor.ReadingThreadMemoAdaptor;
import com.storix.domain.domains.readingthread.adaptor.ReadingThreadMemoLikeAdaptor;
import com.storix.domain.domains.readingthread.domain.ReadingThread;
import com.storix.domain.domains.readingthread.domain.ReadingThreadMemo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoCommand;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoLikeToggleInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import com.storix.domain.domains.readingthread.exception.ReadingThreadForbiddenException;
import com.storix.domain.domains.readingthread.publisher.ReadingThreadMemoLikePublisher;
import com.storix.domain.domains.readingthread.publisher.ReadingThreadStatsPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReadingThreadService {

    private final ReadingThreadAdaptor readingThreadAdaptor;
    private final ReadingThreadMemoAdaptor readingThreadMemoAdaptor;
    private final ReadingThreadMemoLikeAdaptor readingThreadMemoLikeAdaptor;
    private final ReadingThreadStatsPublisher readingThreadStatsPublisher;
    private final ReadingThreadMemoLikePublisher readingThreadMemoLikePublisher;

    // 서재 공개 여부는 UseCase 가 먼저 확인한다
    @Transactional(readOnly = true)
    public ReadingThreadInfo getThread(Long ownerId, Long worksId) {
        return ReadingThreadInfo.from(readingThreadAdaptor.findByUserAndWorks(ownerId, worksId));
    }

    // 같은 작품에 보는 사람의 타래가 없으면 null
    @Transactional(readOnly = true)
    public Long findThreadId(Long userId, Long worksId) {
        return readingThreadAdaptor.findOptionalByUserAndWorks(userId, worksId)
                .map(ReadingThread::getId)
                .orElse(null);
    }

    @Transactional
    public boolean changeVisibility(Long userId, Long worksId, boolean isPublic) {
        ReadingThread thread = readingThreadAdaptor.findByUserAndWorks(userId, worksId);
        thread.changeVisibility(isPublic);
        return thread.isPublic();
    }

    @Transactional(readOnly = true)
    public ReadingThreadStats getStats(Long threadId) {
        return readingThreadMemoAdaptor.findStats(threadId);
    }

    // 서재 목록용. 캐시에 없던 타래만 한 번에 센다
    @Transactional(readOnly = true)
    public Map<Long, ReadingThreadStats> getStatsByThreadIds(List<Long> threadIds) {
        Map<Long, ReadingThreadStats> stats = new HashMap<>();
        readingThreadMemoAdaptor.findStatsByThreads(threadIds)
                .forEach(row -> stats.put(row.threadId(), row.toStats()));
        return stats;
    }

    // 서재 · 타래 공개 여부는 UseCase 가 먼저 확인한다
    @Transactional(readOnly = true)
    public Slice<ReadingThreadMemoInfo> getMemos(Long threadId, Pageable pageable) {
        return readingThreadMemoAdaptor.findByThread(threadId, pageable)
                .map(ReadingThreadMemoInfo::from);
    }

    // 좋아요가 없는 메모는 0 으로 채운다
    @Transactional(readOnly = true)
    public Map<Long, Long> countMemoLikes(List<Long> memoIds) {
        Map<Long, Long> likeCounts = new HashMap<>();
        memoIds.forEach(memoId -> likeCounts.put(memoId, 0L));
        readingThreadMemoLikeAdaptor.countByMemos(memoIds)
                .forEach(count -> likeCounts.put(count.memoId(), count.likeCount()));
        return likeCounts;
    }

    @Transactional(readOnly = true)
    public Set<Long> findLikedMemoIds(Long userId, List<Long> memoIds) {
        return readingThreadMemoLikeAdaptor.findLikedMemoIds(userId, memoIds);
    }

    @Transactional(readOnly = true)
    public ReadingThreadInfo getThreadOfMemo(Long memoId) {
        return ReadingThreadInfo.from(readingThreadMemoAdaptor.findById(memoId).getThread());
    }

    // 서재 공개 여부는 UseCase 가 먼저 확인한다. 누를 때마다 좋아요와 취소가 번갈아 된다
    @Transactional
    public ReadingThreadMemoLikeToggleInfo toggleMemoLike(Long userId, Long memoId) {
        ReadingThreadMemo memo = readingThreadMemoAdaptor.findById(memoId);
        boolean isLiked = !readingThreadMemoLikeAdaptor.unlike(userId, memoId);
        if (isLiked) {
            readingThreadMemoLikeAdaptor.like(userId, memo);
        }
        readingThreadMemoLikePublisher.publishChanged(memoId);
        return new ReadingThreadMemoLikeToggleInfo(memoId, isLiked, readingThreadMemoLikeAdaptor.countByMemo(memoId));
    }

    // 작품 존재 · 성인 작품 권한은 UseCase 가 먼저 확인한다. 타래가 없으면 여기서 만든다
    @Transactional
    public ReadingThreadMemoInfo createMemo(ReadingThreadMemoCommand cmd) {
        ReadingThread created = readingThreadAdaptor.findOrCreate(cmd.userId(), cmd.targetId(), cmd.isPublic());
        ReadingThread thread = readingThreadAdaptor.findByIdForUpdate(created.getId());
        readingThreadMemoAdaptor.validateEpisodeNotTaken(thread.getId(), cmd.episode(), null);

        ReadingThreadMemo memo = readingThreadMemoAdaptor.save(ReadingThreadMemo.of(
                thread, cmd.userId(), cmd.episode(), cmd.content()));
        readingThreadStatsPublisher.publishChanged(thread.getId(), thread.getUserId());
        return ReadingThreadMemoInfo.from(memo);
    }

    @Transactional
    public ReadingThreadMemoInfo updateMemo(ReadingThreadMemoCommand cmd) {
        ReadingThreadMemo memo = readingThreadMemoAdaptor.findById(cmd.targetId());
        if (!memo.isOwnedBy(cmd.userId())) {
            throw ReadingThreadForbiddenException.EXCEPTION;
        }

        ReadingThread thread = readingThreadAdaptor.findByIdForUpdate(memo.getThread().getId());
        readingThreadMemoAdaptor.validateEpisodeNotTaken(thread.getId(), cmd.episode(), memo.getId());

        memo.edit(cmd.episode(), cmd.content());
        readingThreadStatsPublisher.publishChanged(thread.getId(), thread.getUserId());
        return ReadingThreadMemoInfo.from(memo);
    }

    // 마지막 메모를 지우면 타래도 지워 서재에서 빠진다.
    // 동시에 두 메모를 지울 때 잠금 뒤 집계가 상대 삭제를 보도록 READ COMMITTED 로 돈다
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void deleteMemo(Long userId, Long memoId) {
        ReadingThreadMemo memo = readingThreadMemoAdaptor.findById(memoId);
        if (!memo.isOwnedBy(userId)) {
            throw ReadingThreadForbiddenException.EXCEPTION;
        }

        ReadingThread thread = readingThreadAdaptor.findByIdForUpdate(memo.getThread().getId());
        readingThreadMemoLikeAdaptor.deleteAllByMemo(memo);
        readingThreadMemoAdaptor.delete(memo);
        if (readingThreadMemoAdaptor.findStats(thread.getId()).memoCount() == 0) {
            readingThreadAdaptor.delete(thread);
        }
        readingThreadStatsPublisher.publishChanged(thread.getId(), thread.getUserId());
        readingThreadMemoLikePublisher.publishChanged(memoId);
    }
}
