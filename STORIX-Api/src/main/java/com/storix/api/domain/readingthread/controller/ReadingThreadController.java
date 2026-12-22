package com.storix.api.domain.readingthread.controller;

import com.storix.api.domain.readingthread.controller.dto.ReadingThreadMemoCreateRequest;
import com.storix.api.domain.readingthread.controller.dto.ReadingThreadMemoRequest;
import com.storix.api.domain.readingthread.controller.dto.ReadingThreadMemoResponse;
import com.storix.api.domain.readingthread.controller.dto.ReadingThreadResponse;
import com.storix.api.domain.readingthread.controller.dto.ReadingThreadVisibilityRequest;
import com.storix.api.domain.readingthread.usecase.ReadingThreadUseCase;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoLikeToggleInfo;
import com.storix.domain.domains.user.adaptor.AuthUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/v1/reading-threads")
@RequiredArgsConstructor
@Tag(name = "읽는 타래", description = "읽는 타래 API")
public class ReadingThreadController {

    private static final int MEMO_PAGE_SIZE = 20;

    private final ReadingThreadUseCase readingThreadUseCase;

    @GetMapping("/users/{userId}/works/{worksId}")
    @Operation(summary = "[1] 타래 상세 상단", description = "타래 상세 화면 상단 작품 정보, 진행 상태, 맨 아래 별점 · 리뷰입니다. 내 타래면 userId 에 내 id 를 넣어주세요.   \n" +
            "- lastEpisode 는 이 타래에서 메모를 남긴 가장 높은 회차입니다   \n" +
            "- myLastEpisode 는 보는 사람이 이 작품에 남긴 가장 높은 회차(내 진도)입니다. 내 타래면 lastEpisode 와 같고, 이 작품에 내 타래가 없으면 null   \n" +
            "- isPublic 은 타래 공개 여부입니다. 남의 비공개 타래면 isLocked 가 true 이고 memoCount · lastEpisode 가 null 입니다. 리뷰는 그대로 내려갑니다   \n" +
            "- review 는 그 사용자가 이 작품에 남긴 별점 · 리뷰입니다(작성일 createdAt, 좋아요 수 likeCount 포함). 없으면 null   \n" +
            "- 타래가 없으면 404 (READING_THREAD_ERROR_001)   \n" +
            "- 남의 타래인데 서재가 비공개면 403 (READING_THREAD_ERROR_006). 차단 관계면 차단 에러")
    public CustomResponse<ReadingThreadResponse> getThread(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @PathVariable Long userId,
            @PathVariable Long worksId
    ) {
        return readingThreadUseCase.getThread(authUserDetails.getUserId(), userId, worksId);
    }

    @GetMapping("/users/{userId}/works/{worksId}/memos")
    @Operation(summary = "[2] 읽타 메모 목록", description = "회차순(episode 오름차순)으로 20개씩 내려갑니다.   \n" +
            "무한 스크롤로 hasNext 가 true 면 page 를 올려 불러주세요.   \n" +
            "- 남의 타래인데 서재가 비공개면 403 (READING_THREAD_ERROR_006), 타래가 비공개면 403 (READING_THREAD_ERROR_007)   \n" +
            "- likeCount 는 메모 좋아요 수, isLiked 는 내가 좋아요를 눌렀는지입니다")
    public CustomResponse<Slice<ReadingThreadMemoResponse>> getMemos(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @PathVariable Long userId,
            @PathVariable Long worksId,
            @RequestParam(defaultValue = "0") @Min(0) int page
    ) {
        return readingThreadUseCase.getMemos(authUserDetails.getUserId(), userId, worksId, PageRequest.of(page, MEMO_PAGE_SIZE));
    }

    @PostMapping("/memos")
    @Operation(summary = "[3] 읽타 메모 작성", description = "이 작품 타래가 없으면 첫 메모와 함께 만들어져 서재에 들어갑니다.   \n" +
            "메모 하나에 회차 하나입니다.   \n" +
            "- isPublic 은 이 작품의 첫 메모일 때만 타래 공개 여부로 쓰입니다. 안 보내면 공개. 이미 타래가 있으면 무시합니다   \n" +
            "- 회차당 메모는 하나입니다. 이미 메모가 있는 회차면 409 (READING_THREAD_ERROR_005)   \n" +
            "- 회차는 1 ~ 99999, 메모는 500자까지   \n" +
            "- 성인 작품인데 성인 인증이 안 됐으면 403 (ADULT_VERIFICATION_ERROR_008)")
    public CustomResponse<ReadingThreadMemoInfo> createMemo(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @Valid @RequestBody ReadingThreadMemoCreateRequest req
    ) {
        return readingThreadUseCase.createMemo(authUserDetails.getUserId(), req);
    }

    @PatchMapping("/memos/{memoId}")
    @Operation(summary = "[4] 읽타 메모 수정", description = "회차와 내용을 모두 보내주세요. 규칙은 작성과 같습니다.   \n" +
            "- 내 메모가 아니면 403 (READING_THREAD_ERROR_002)")
    public CustomResponse<ReadingThreadMemoInfo> updateMemo(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @PathVariable Long memoId,
            @Valid @RequestBody ReadingThreadMemoRequest req
    ) {
        return readingThreadUseCase.updateMemo(authUserDetails.getUserId(), memoId, req);
    }

    @DeleteMapping("/memos/{memoId}")
    @Operation(summary = "[5] 읽타 메모 삭제", description = "마지막 메모를 지우면 타래도 지워져 서재에서 빠집니다. 같은 작품에 별점 · 리뷰가 있으면 그쪽으로는 서재에 남습니다.   \n" +
            "- 내 메모가 아니면 403 (READING_THREAD_ERROR_002)")
    public CustomResponse<Void> deleteMemo(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @PathVariable Long memoId
    ) {
        return readingThreadUseCase.deleteMemo(authUserDetails.getUserId(), memoId);
    }

    @PostMapping("/memos/{memoId}/like")
    @Operation(summary = "[6] 읽타 메모 좋아요", description = "누를 때마다 좋아요와 취소가 번갈아 됩니다. 바뀐 좋아요 여부와 좋아요 수가 내려갑니다.   \n" +
            "- 내 메모에도 누를 수 있습니다   \n" +
            "- 메모가 없으면 404 (READING_THREAD_ERROR_003)   \n" +
            "- 남의 메모인데 서재가 비공개면 403 (READING_THREAD_ERROR_006), 타래가 비공개면 403 (READING_THREAD_ERROR_007). 차단 관계면 차단 에러")
    public CustomResponse<ReadingThreadMemoLikeToggleInfo> toggleMemoLike(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @PathVariable Long memoId
    ) {
        return readingThreadUseCase.toggleMemoLike(authUserDetails.getUserId(), memoId);
    }

    @PutMapping("/works/{worksId}/visibility")
    @Operation(summary = "[7] 타래 공개 여부 변경", description = "내 타래의 공개 여부를 바꿉니다. 바뀐 공개 여부가 내려갑니다.   \n" +
            "서재가 비공개면 타래 설정과 관계없이 남에게 안 보입니다.   \n" +
            "- 이 작품에 내 타래가 없으면 404 (READING_THREAD_ERROR_001)")
    public CustomResponse<Boolean> changeVisibility(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @PathVariable Long worksId,
            @Valid @RequestBody ReadingThreadVisibilityRequest req
    ) {
        return readingThreadUseCase.changeVisibility(authUserDetails.getUserId(), worksId, req);
    }
}
