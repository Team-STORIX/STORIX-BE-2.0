package com.storix.domain.domains.readingthread.adaptor;

import com.storix.domain.domains.readingthread.domain.ReadingThreadMemo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStatsByThread;
import com.storix.domain.domains.readingthread.exception.DuplicatedEpisodeMemoException;
import com.storix.domain.domains.readingthread.exception.ReadingThreadMemoNotFoundException;
import com.storix.domain.domains.readingthread.repository.ReadingThreadMemoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReadingThreadMemoAdaptor {

    private final ReadingThreadMemoRepository readingThreadMemoRepository;

    public ReadingThreadMemo save(ReadingThreadMemo memo) {
        return readingThreadMemoRepository.save(memo);
    }

    public ReadingThreadMemo findById(Long memoId) {
        return readingThreadMemoRepository.findById(memoId)
                .orElseThrow(() -> ReadingThreadMemoNotFoundException.EXCEPTION);
    }

    public Slice<ReadingThreadMemo> findByThread(Long threadId, Pageable pageable) {
        return readingThreadMemoRepository.findByThreadIdOrderByEpisodeAsc(threadId, pageable);
    }

    public void validateEpisodeNotTaken(Long threadId, int episode, Long excludeMemoId) {
        if (readingThreadMemoRepository.existsEpisode(threadId, episode, excludeMemoId)) {
            throw DuplicatedEpisodeMemoException.EXCEPTION;
        }
    }

    public ReadingThreadStats findStats(Long threadId) {
        return readingThreadMemoRepository.findStatsByThreadId(threadId);
    }

    public List<ReadingThreadStatsByThread> findStatsByThreads(Collection<Long> threadIds) {
        if (threadIds.isEmpty()) {
            return List.of();
        }
        return readingThreadMemoRepository.findStatsByThreadIds(threadIds);
    }

    public void delete(ReadingThreadMemo memo) {
        readingThreadMemoRepository.delete(memo);
    }
}
