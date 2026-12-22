package com.storix.domain.domains.readingthread.adaptor;

import com.storix.domain.domains.readingthread.domain.ReadingThread;
import com.storix.domain.domains.readingthread.exception.ReadingThreadNotFoundException;
import com.storix.domain.domains.readingthread.repository.ReadingThreadMemoLikeRepository;
import com.storix.domain.domains.readingthread.repository.ReadingThreadMemoRepository;
import com.storix.domain.domains.readingthread.repository.ReadingThreadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ReadingThreadAdaptor {

    private final ReadingThreadRepository readingThreadRepository;
    private final ReadingThreadMemoRepository readingThreadMemoRepository;
    private final ReadingThreadMemoLikeRepository readingThreadMemoLikeRepository;

    // 첫 메모를 쓸 때 만든다. 동시에 처음 쓰면 UK 에 걸려 한쪽은 409
    public ReadingThread findOrCreate(Long userId, Long worksId, boolean isPublic) {
        return readingThreadRepository.findByUserIdAndWorksId(userId, worksId)
                .orElseGet(() -> readingThreadRepository.save(ReadingThread.of(userId, worksId, isPublic)));
    }

    public Optional<ReadingThread> findOptionalByUserAndWorks(Long userId, Long worksId) {
        return readingThreadRepository.findByUserIdAndWorksId(userId, worksId);
    }

    public ReadingThread findByUserAndWorks(Long userId, Long worksId) {
        return readingThreadRepository.findByUserIdAndWorksId(userId, worksId)
                .orElseThrow(() -> ReadingThreadNotFoundException.EXCEPTION);
    }

    public ReadingThread findByIdForUpdate(Long threadId) {
        return readingThreadRepository.findByIdForUpdate(threadId)
                .orElseThrow(() -> ReadingThreadNotFoundException.EXCEPTION);
    }

    public void delete(ReadingThread thread) {
        readingThreadRepository.deleteThread(thread.getId());
    }

    public long countByUserId(Long userId) {
        return readingThreadRepository.countByUserId(userId);
    }

    public List<ReadingThread> findAllByWorksId(Long worksId) {
        return readingThreadRepository.findAllByWorksId(worksId);
    }

    public long countByWorksId(Long worksId) {
        return readingThreadRepository.countByWorksId(worksId);
    }

    // 작품 병합. 같은 유저 타래가 양쪽에 있으면 drop 쪽 메모를 keep 쪽 타래로 옮기고 drop 타래를 지운다.
    // 같은 회차 메모가 양쪽에 있으면 keep 쪽 메모를 남긴다. 한쪽이라도 비공개였으면 keep 도 비공개로 둔다.
    // 메모가 늘어난 keep 타래를 돌려준다
    public List<ReadingThread> mergeDuplicatedThreads(Long fromWorksId, Long toWorksId) {
        return readingThreadRepository.findDuplicatedThreads(fromWorksId, toWorksId).stream()
                .map(drop -> {
                    ReadingThread keep = readingThreadRepository.findByUserIdAndWorksId(drop.getUserId(), toWorksId)
                            .orElseThrow(() -> ReadingThreadNotFoundException.EXCEPTION);
                    List<Long> takenMemoIds = readingThreadMemoRepository.findTakenEpisodeMemoIds(drop, keep);
                    if (!takenMemoIds.isEmpty()) {
                        readingThreadMemoLikeRepository.deleteAllByMemoIds(takenMemoIds);
                        readingThreadMemoRepository.deleteAllByIds(takenMemoIds);
                    }
                    readingThreadMemoRepository.moveThread(drop, keep);
                    if (!drop.isPublic()) {
                        readingThreadRepository.makePrivate(keep.getId());
                    }
                    readingThreadRepository.deleteThread(drop.getId());
                    return keep;
                })
                .toList();
    }

    public int moveWorks(Long fromWorksId, Long toWorksId) {
        return readingThreadRepository.moveWorks(fromWorksId, toWorksId);
    }
}
