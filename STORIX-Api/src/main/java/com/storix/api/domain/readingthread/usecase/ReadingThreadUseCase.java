package com.storix.api.domain.readingthread.usecase;

import com.storix.api.domain.readingthread.controller.dto.ReadingThreadMemoCreateRequest;
import com.storix.api.domain.readingthread.controller.dto.ReadingThreadMemoRequest;
import com.storix.api.domain.readingthread.controller.dto.ReadingThreadMemoResponse;
import com.storix.api.domain.readingthread.controller.dto.ReadingThreadVisibilityRequest;
import com.storix.api.domain.readingthread.helper.ReadingThreadStatsReadHelper;
import com.storix.api.domain.readingthread.controller.dto.ReadingThreadResponse;
import com.storix.common.annotation.UseCase;
import com.storix.common.code.SuccessCode;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.plus.dto.SliceReviewInfo;
import com.storix.domain.domains.plus.service.ReviewService;
import com.storix.domain.domains.profile.service.OtherProfileService;
import com.storix.domain.domains.readingthread.dto.ReadingThreadInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoCommand;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoLikeToggleInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import com.storix.domain.domains.readingthread.exception.ReadingThreadPrivateException;
import com.storix.domain.domains.readingthread.exception.ReadingThreadPrivateLibraryException;
import com.storix.domain.domains.readingthread.service.ReadingThreadMemoLikeCacheHelper;
import com.storix.domain.domains.readingthread.service.ReadingThreadService;
import com.storix.domain.domains.works.application.helper.AdultWorksHelper;
import com.storix.domain.domains.works.dto.WorksHeaderInfo;
import com.storix.domain.domains.works.service.WorksService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.List;
import java.util.Map;
import java.util.Set;

@UseCase
@RequiredArgsConstructor
public class ReadingThreadUseCase {

    private final ReadingThreadService readingThreadService;
    private final ReadingThreadStatsReadHelper readingThreadStatsReadHelper;
    private final ReadingThreadMemoLikeCacheHelper readingThreadMemoLikeCacheHelper;
    private final OtherProfileService otherProfileService;
    private final WorksService worksService;
    private final ReviewService reviewService;
    private final AdultWorksHelper adultWorksHelper;

    public CustomResponse<ReadingThreadResponse> getThread(Long viewerId, Long ownerId, Long worksId) {
        if (!ownerId.equals(viewerId) && !otherProfileService.isLibraryPublic(viewerId, ownerId)) {
            throw ReadingThreadPrivateLibraryException.EXCEPTION;
        }

        // 비공개 타래여도 리뷰와 작품 정보는 보여주고, 메모 수 · 회차는 응답에서 비운다
        ReadingThreadInfo thread = readingThreadService.getThread(ownerId, worksId);
        ReadingThreadStats stats = readingThreadStatsReadHelper.getStats(thread.threadId());
        ReadingThreadStats myStats = stats;
        if (!ownerId.equals(viewerId)) {
            Long myThreadId = readingThreadService.findThreadId(viewerId, worksId);
            myStats = myThreadId != null ? readingThreadStatsReadHelper.getStats(myThreadId) : null;
        }
        WorksHeaderInfo works = worksService.getWorksHeader(viewerId, worksId);
        SliceReviewInfo review = reviewService.findMyReview(ownerId, worksId);

        return CustomResponse.onSuccess(SuccessCode.READING_THREAD_LOAD_SUCCESS,
                ReadingThreadResponse.of(thread, viewerId, stats, myStats, works, review));
    }

    public CustomResponse<Slice<ReadingThreadMemoResponse>> getMemos(Long viewerId, Long ownerId, Long worksId, Pageable pageable) {
        if (!ownerId.equals(viewerId) && !otherProfileService.isLibraryPublic(viewerId, ownerId)) {
            throw ReadingThreadPrivateLibraryException.EXCEPTION;
        }

        ReadingThreadInfo thread = readingThreadService.getThread(ownerId, worksId);
        if (thread.isHiddenFrom(viewerId)) {
            throw ReadingThreadPrivateException.EXCEPTION;
        }

        Slice<ReadingThreadMemoInfo> memos = readingThreadService.getMemos(thread.threadId(), pageable);
        List<Long> memoIds = memos.map(ReadingThreadMemoInfo::memoId).getContent();

        // 좋아요 수는 캐시에서 한 번에 꺼내고, 없는 메모만 DB 에서 한 번에 센다
        Map<Long, Long> likeCounts = readingThreadMemoLikeCacheHelper.findAll(memoIds);
        List<Long> missedIds = memoIds.stream().filter(id -> !likeCounts.containsKey(id)).toList();
        if (!missedIds.isEmpty()) {
            Map<Long, Long> counted = readingThreadService.countMemoLikes(missedIds);
            readingThreadMemoLikeCacheHelper.saveAll(counted);
            likeCounts.putAll(counted);
        }
        Set<Long> likedIds = readingThreadService.findLikedMemoIds(viewerId, memoIds);

        return CustomResponse.onSuccess(SuccessCode.READING_THREAD_MEMOS_LOAD_SUCCESS,
                memos.map(memo -> ReadingThreadMemoResponse.of(
                        memo, likeCounts.get(memo.memoId()), likedIds.contains(memo.memoId()))));
    }

    public CustomResponse<ReadingThreadMemoLikeToggleInfo> toggleMemoLike(Long userId, Long memoId) {
        ReadingThreadInfo thread = readingThreadService.getThreadOfMemo(memoId);
        if (!thread.userId().equals(userId) && !otherProfileService.isLibraryPublic(userId, thread.userId())) {
            throw ReadingThreadPrivateLibraryException.EXCEPTION;
        }
        if (thread.isHiddenFrom(userId)) {
            throw ReadingThreadPrivateException.EXCEPTION;
        }

        return CustomResponse.onSuccess(SuccessCode.READING_THREAD_MEMO_LIKE_SUCCESS,
                readingThreadService.toggleMemoLike(userId, memoId));
    }

    public CustomResponse<ReadingThreadMemoInfo> createMemo(Long userId, ReadingThreadMemoCreateRequest req) {
        adultWorksHelper.CheckUserAuthorityWithWorks(userId, req.worksId());
        ReadingThreadMemoCommand cmd = new ReadingThreadMemoCommand(
                userId, req.worksId(), req.episode(), req.content(), req.isPublicOrDefault());
        return CustomResponse.onSuccess(SuccessCode.READING_THREAD_MEMO_CREATE_SUCCESS,
                readingThreadService.createMemo(cmd));
    }

    public CustomResponse<ReadingThreadMemoInfo> updateMemo(Long userId, Long memoId, ReadingThreadMemoRequest req) {
        ReadingThreadMemoCommand cmd = new ReadingThreadMemoCommand(
                userId, memoId, req.episode(), req.content(), true);
        return CustomResponse.onSuccess(SuccessCode.READING_THREAD_MEMO_UPDATE_SUCCESS,
                readingThreadService.updateMemo(cmd));
    }

    public CustomResponse<Boolean> changeVisibility(Long userId, Long worksId, ReadingThreadVisibilityRequest req) {
        return CustomResponse.onSuccess(SuccessCode.READING_THREAD_VISIBILITY_SUCCESS,
                readingThreadService.changeVisibility(userId, worksId, req.isPublic()));
    }

    public CustomResponse<Void> deleteMemo(Long userId, Long memoId) {
        readingThreadService.deleteMemo(userId, memoId);
        return CustomResponse.onSuccess(SuccessCode.READING_THREAD_MEMO_DELETE_SUCCESS);
    }
}
