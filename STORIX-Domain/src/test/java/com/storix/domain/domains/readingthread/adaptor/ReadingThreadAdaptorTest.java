package com.storix.domain.domains.readingthread.adaptor;

import com.storix.domain.domains.readingthread.domain.ReadingThread;
import com.storix.domain.domains.readingthread.repository.ReadingThreadMemoLikeRepository;
import com.storix.domain.domains.readingthread.repository.ReadingThreadMemoRepository;
import com.storix.domain.domains.readingthread.repository.ReadingThreadRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("[읽는 타래] 작품 병합")
class ReadingThreadAdaptorTest {

    @Mock
    private ReadingThreadRepository readingThreadRepository;
    @Mock
    private ReadingThreadMemoRepository readingThreadMemoRepository;
    @Mock
    private ReadingThreadMemoLikeRepository readingThreadMemoLikeRepository;
    @InjectMocks
    private ReadingThreadAdaptor readingThreadAdaptor;

    private static ReadingThread thread(long id, long userId, long worksId) {
        ReadingThread thread = ReadingThread.of(userId, worksId, true);
        ReflectionTestUtils.setField(thread, "id", id);
        return thread;
    }

    @Test
    @DisplayName("같은 유저 타래가 양쪽에 있으면 drop 쪽 메모를 keep 타래로 옮기고 drop 타래를 지운 뒤 keep 타래를 돌려준다")
    void mergeDuplicatedThreads() {
        ReadingThread drop = thread(20L, 7L, 2L);
        ReadingThread keep = thread(10L, 7L, 1L);
        given(readingThreadRepository.findDuplicatedThreads(2L, 1L)).willReturn(List.of(drop));
        given(readingThreadRepository.findByUserIdAndWorksId(7L, 1L)).willReturn(Optional.of(keep));

        List<ReadingThread> merged = readingThreadAdaptor.mergeDuplicatedThreads(2L, 1L);

        assertThat(merged).containsExactly(keep);
        verify(readingThreadMemoRepository).moveThread(drop, keep);
        verify(readingThreadRepository).deleteThread(20L);
        verify(readingThreadMemoRepository, never()).deleteAllByIds(any());
        verify(readingThreadRepository, never()).makePrivate(any());
    }

    @Test
    @DisplayName("drop 타래가 비공개였으면 메모를 옮긴 keep 타래도 비공개로 둔다")
    void mergeKeepsPrivateThreadPrivate() {
        ReadingThread drop = thread(20L, 7L, 2L);
        drop.changeVisibility(false);
        ReadingThread keep = thread(10L, 7L, 1L);
        given(readingThreadRepository.findDuplicatedThreads(2L, 1L)).willReturn(List.of(drop));
        given(readingThreadRepository.findByUserIdAndWorksId(7L, 1L)).willReturn(Optional.of(keep));

        readingThreadAdaptor.mergeDuplicatedThreads(2L, 1L);

        verify(readingThreadRepository).makePrivate(10L);
    }

    @Test
    @DisplayName("같은 회차 메모가 양쪽에 있으면 drop 쪽 메모와 그 좋아요를 지우고 나머지를 옮긴다")
    void mergeDuplicatedThreadsDropsTakenEpisodes() {
        ReadingThread drop = thread(20L, 7L, 2L);
        ReadingThread keep = thread(10L, 7L, 1L);
        given(readingThreadRepository.findDuplicatedThreads(2L, 1L)).willReturn(List.of(drop));
        given(readingThreadRepository.findByUserIdAndWorksId(7L, 1L)).willReturn(Optional.of(keep));
        given(readingThreadMemoRepository.findTakenEpisodeMemoIds(drop, keep)).willReturn(List.of(31L, 32L));

        readingThreadAdaptor.mergeDuplicatedThreads(2L, 1L);

        InOrder order = inOrder(readingThreadMemoLikeRepository, readingThreadMemoRepository);
        order.verify(readingThreadMemoLikeRepository).deleteAllByMemoIds(List.of(31L, 32L));
        order.verify(readingThreadMemoRepository).deleteAllByIds(List.of(31L, 32L));
        order.verify(readingThreadMemoRepository).moveThread(drop, keep);
    }
}
