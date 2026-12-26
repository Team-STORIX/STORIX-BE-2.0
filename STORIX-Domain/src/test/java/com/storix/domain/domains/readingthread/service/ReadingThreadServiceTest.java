package com.storix.domain.domains.readingthread.service;

import com.storix.domain.domains.readingthread.adaptor.ReadingThreadAdaptor;
import com.storix.domain.domains.readingthread.adaptor.ReadingThreadMemoAdaptor;
import com.storix.domain.domains.readingthread.adaptor.ReadingThreadMemoLikeAdaptor;
import com.storix.domain.domains.readingthread.domain.ReadingThread;
import com.storix.domain.domains.readingthread.domain.ReadingThreadMemo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoCommand;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoLikeCount;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoLikeToggleInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import com.storix.domain.domains.readingthread.exception.DuplicatedEpisodeMemoException;
import com.storix.domain.domains.readingthread.exception.ReadingThreadForbiddenException;
import com.storix.domain.domains.readingthread.publisher.ReadingThreadMemoLikePublisher;
import com.storix.domain.domains.readingthread.publisher.ReadingThreadStatsPublisher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("[읽는 타래] 회차 메모")
class ReadingThreadServiceTest {

    @Mock
    private ReadingThreadAdaptor readingThreadAdaptor;
    @Mock
    private ReadingThreadMemoAdaptor readingThreadMemoAdaptor;
    @Mock
    private ReadingThreadMemoLikeAdaptor readingThreadMemoLikeAdaptor;
    @Mock
    private ReadingThreadStatsPublisher readingThreadStatsPublisher;
    @Mock
    private ReadingThreadMemoLikePublisher readingThreadMemoLikePublisher;
    @InjectMocks
    private ReadingThreadService readingThreadService;

    private static ReadingThread thread(long id, long userId) {
        ReadingThread thread = ReadingThread.of(userId, 100L, true);
        ReflectionTestUtils.setField(thread, "id", id);
        return thread;
    }

    private static ReadingThreadMemo memo(long id, ReadingThread thread, long userId) {
        ReadingThreadMemo memo = ReadingThreadMemo.of(thread, userId, 3, "메모");
        ReflectionTestUtils.setField(memo, "id", id);
        return memo;
    }

    @Test
    @DisplayName("첫 메모를 쓰면 고른 공개 여부로 타래를 만들고 메모를 붙인 뒤 통계 캐시를 지운다")
    void createFirstMemo() {
        ReadingThread thread = thread(10L, 1L);
        given(readingThreadAdaptor.findOrCreate(1L, 100L, false)).willReturn(thread);
        given(readingThreadAdaptor.findByIdForUpdate(10L)).willReturn(thread);
        given(readingThreadMemoAdaptor.save(any())).willAnswer(invocation -> invocation.getArgument(0));

        readingThreadService.createMemo(new ReadingThreadMemoCommand(1L, 100L, 144, "메모", false));

        verify(readingThreadMemoAdaptor).validateEpisodeNotTaken(10L, 144, null);
        verify(readingThreadMemoAdaptor).save(any());
        verify(readingThreadStatsPublisher).publishChanged(10L, 1L);
    }

    @Test
    @DisplayName("타래 공개 여부를 바꾼다")
    void changeVisibility() {
        ReadingThread thread = thread(10L, 1L);
        given(readingThreadAdaptor.findByUserAndWorks(1L, 100L)).willReturn(thread);

        boolean isPublic = readingThreadService.changeVisibility(1L, 100L, false);

        assertThat(isPublic).isFalse();
        assertThat(thread.isPublic()).isFalse();
    }

    @Test
    @DisplayName("비공개 타래는 주인에게만 보이고, 공개 타래는 누구에게나 보인다")
    void hiddenFromOthersOnlyWhenPrivate() {
        ReadingThread thread = thread(10L, 1L);
        thread.changeVisibility(false);
        ReadingThreadInfo privateInfo = ReadingThreadInfo.from(thread);
        ReadingThreadInfo publicInfo = ReadingThreadInfo.from(thread(11L, 1L));

        assertThat(privateInfo.isHiddenFrom(1L)).isFalse();
        assertThat(privateInfo.isHiddenFrom(2L)).isTrue();
        assertThat(publicInfo.isHiddenFrom(2L)).isFalse();
    }

    @Test
    @DisplayName("이미 메모가 있는 회차면 저장하지 않는다")
    void createMemoOnTakenEpisode() {
        ReadingThread thread = thread(10L, 1L);
        given(readingThreadAdaptor.findOrCreate(1L, 100L, true)).willReturn(thread);
        given(readingThreadAdaptor.findByIdForUpdate(10L)).willReturn(thread);
        willThrow(DuplicatedEpisodeMemoException.EXCEPTION)
                .given(readingThreadMemoAdaptor).validateEpisodeNotTaken(10L, 144, null);

        assertThatThrownBy(() -> readingThreadService.createMemo(new ReadingThreadMemoCommand(1L, 100L, 144, "메모", true)))
                .isEqualTo(DuplicatedEpisodeMemoException.EXCEPTION);
        verify(readingThreadMemoAdaptor, never()).save(any());
    }

    @Test
    @DisplayName("메모를 고칠 때는 자기 자신을 빼고 회차가 겹치는지 본다")
    void updateMemoExcludesItself() {
        ReadingThread thread = thread(10L, 1L);
        ReadingThreadMemo memo = memo(50L, thread, 1L);
        given(readingThreadMemoAdaptor.findById(50L)).willReturn(memo);
        given(readingThreadAdaptor.findByIdForUpdate(10L)).willReturn(thread);

        readingThreadService.updateMemo(new ReadingThreadMemoCommand(1L, 50L, 4, "고침", true));

        verify(readingThreadMemoAdaptor).validateEpisodeNotTaken(10L, 4, 50L);
        assertThat(memo.getEpisode()).isEqualTo(4);
        verify(readingThreadStatsPublisher).publishChanged(10L, 1L);
    }

    @Test
    @DisplayName("남의 메모는 고칠 수 없다")
    void updateOthersMemo() {
        given(readingThreadMemoAdaptor.findById(50L)).willReturn(memo(50L, thread(10L, 2L), 2L));

        assertThatThrownBy(() -> readingThreadService.updateMemo(new ReadingThreadMemoCommand(1L, 50L, 4, "고침", true)))
                .isEqualTo(ReadingThreadForbiddenException.EXCEPTION);
    }

    @Test
    @DisplayName("마지막 메모를 지우면 타래도 지운다")
    void deleteLastMemo() {
        ReadingThread thread = thread(10L, 1L);
        ReadingThreadMemo memo = memo(50L, thread, 1L);
        given(readingThreadMemoAdaptor.findById(50L)).willReturn(memo);
        given(readingThreadAdaptor.findByIdForUpdate(10L)).willReturn(thread);
        given(readingThreadMemoAdaptor.findStats(10L)).willReturn(new ReadingThreadStats(0L, null));

        readingThreadService.deleteMemo(1L, 50L);

        verify(readingThreadMemoLikeAdaptor).deleteAllByMemo(memo);
        verify(readingThreadMemoAdaptor).delete(memo);
        verify(readingThreadAdaptor).delete(thread);
        verify(readingThreadStatsPublisher).publishChanged(10L, 1L);
        verify(readingThreadMemoLikePublisher).publishChanged(50L);
    }

    @Test
    @DisplayName("메모가 남아 있으면 타래는 그대로 둔다")
    void deleteMemoKeepsThread() {
        ReadingThread thread = thread(10L, 1L);
        given(readingThreadMemoAdaptor.findById(50L)).willReturn(memo(50L, thread, 1L));
        given(readingThreadAdaptor.findByIdForUpdate(10L)).willReturn(thread);
        given(readingThreadMemoAdaptor.findStats(10L)).willReturn(new ReadingThreadStats(2L, 13));

        readingThreadService.deleteMemo(1L, 50L);

        verify(readingThreadAdaptor, never()).delete(any());
    }

    @Test
    @DisplayName("남의 메모는 지울 수 없다")
    void deleteOthersMemo() {
        given(readingThreadMemoAdaptor.findById(50L)).willReturn(memo(50L, thread(10L, 2L), 2L));

        assertThatThrownBy(() -> readingThreadService.deleteMemo(1L, 50L))
                .isEqualTo(ReadingThreadForbiddenException.EXCEPTION);
        verify(readingThreadMemoAdaptor, never()).delete(any());
        verify(readingThreadMemoLikeAdaptor, never()).deleteAllByMemo(any());
    }

    @Test
    @DisplayName("좋아요가 없던 메모에 누르면 좋아요를 남기고 좋아요 수 캐시를 지운다")
    void likeMemo() {
        ReadingThreadMemo memo = memo(50L, thread(10L, 2L), 2L);
        given(readingThreadMemoAdaptor.findById(50L)).willReturn(memo);
        given(readingThreadMemoLikeAdaptor.unlike(1L, 50L)).willReturn(false);
        given(readingThreadMemoLikeAdaptor.countByMemo(50L)).willReturn(1L);

        ReadingThreadMemoLikeToggleInfo result = readingThreadService.toggleMemoLike(1L, 50L);

        assertThat(result.isLiked()).isTrue();
        assertThat(result.likeCount()).isEqualTo(1L);
        verify(readingThreadMemoLikeAdaptor).like(1L, memo);
        verify(readingThreadMemoLikePublisher).publishChanged(50L);
    }

    @Test
    @DisplayName("이미 좋아요한 메모에 누르면 좋아요를 취소한다")
    void unlikeMemo() {
        given(readingThreadMemoAdaptor.findById(50L)).willReturn(memo(50L, thread(10L, 2L), 2L));
        given(readingThreadMemoLikeAdaptor.unlike(1L, 50L)).willReturn(true);
        given(readingThreadMemoLikeAdaptor.countByMemo(50L)).willReturn(0L);

        ReadingThreadMemoLikeToggleInfo result = readingThreadService.toggleMemoLike(1L, 50L);

        assertThat(result.isLiked()).isFalse();
        assertThat(result.likeCount()).isZero();
        verify(readingThreadMemoLikeAdaptor, never()).like(any(), any());
        verify(readingThreadMemoLikePublisher).publishChanged(50L);
    }

    @Test
    @DisplayName("좋아요 수를 셀 때 좋아요가 없는 메모는 0 으로 채운다")
    void countMemoLikesFillsZero() {
        given(readingThreadMemoLikeAdaptor.countByMemos(List.of(50L, 51L)))
                .willReturn(List.of(new ReadingThreadMemoLikeCount(50L, 3L)));

        assertThat(readingThreadService.countMemoLikes(List.of(50L, 51L)))
                .isEqualTo(Map.of(50L, 3L, 51L, 0L));
    }
}
