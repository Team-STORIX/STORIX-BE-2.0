package com.storix.api.domain.aichat.controller;

import com.storix.api.domain.aichat.controller.dto.AiChatEntryResponse;
import com.storix.api.domain.aichat.controller.dto.AiChatFeedbackRequest;
import com.storix.api.domain.aichat.controller.dto.AiChatMessagesResponse;
import com.storix.api.domain.aichat.controller.dto.AiChatReportRequest;
import com.storix.api.domain.aichat.controller.dto.AiChatSettingRequest;
import com.storix.api.domain.aichat.controller.dto.AiChatSettingResponse;
import com.storix.api.domain.aichat.usecase.AiChatEntryUseCase;
import com.storix.api.domain.aichat.usecase.AiChatFeedbackUseCase;
import com.storix.api.domain.aichat.usecase.AiChatHistoryUseCase;
import com.storix.api.domain.aichat.usecase.AiChatSettingUseCase;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.user.adaptor.AuthUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/ai/chat")
@RequiredArgsConstructor
@Tag(name = "AI 작품 검색", description = "AI 작품 검색 API")
public class AiChatController {

    private final AiChatEntryUseCase aiChatEntryUseCase;
    private final AiChatSettingUseCase aiChatSettingUseCase;
    private final AiChatHistoryUseCase aiChatHistoryUseCase;
    private final AiChatFeedbackUseCase aiChatFeedbackUseCase;

    @GetMapping
    @Operation(summary = "[1] 진입", description = "AI 작품 검색 화면에 들어올 때 호출해주세요.   \n" +
            "대화방은 사용자당 하나라 따로 만들지 않습니다.   \n\n" +
            "**onboarding 이 있으면** steps 를 순서대로 말풍선으로 보여 주세요.   \n" +
            "- 선택지가 있는 단계(ADULT · WORKS_TYPE · LIBRARY_WORK)는 고른 값을 모아 마지막에 [3] 챗봇 설정 저장으로 보냅니다. 이때 onboardingVersion 에 onboarding.version 을 그대로 넣어주세요   \n" +
            "- ADULT 단계는 성인 인증된 사용자에게만 내려갑니다. 없으면 19금은 false 로 저장합니다   \n" +
            "- WORKS_TYPE 에서 ANY(상관없음)를 고르면 worksTypes 를 빈 배열로 보냅니다   \n" +
            "- LIBRARY_WORK 는 서재에 작품이 있을 때만 내려갑니다. PICK 이면 내 서재에서 한 작품을 골라 preferredWorksId 로, SKIP 이면 null 로 보냅니다   \n" +
            "- 건너뛰기는 LIBRARY_WORK 단계에만 있습니다. 온보딩 전체는 건너뛸 수 없습니다   \n" +
            "- WORKS_TYPE 의 helpText 는 말풍선 아래 도움말입니다   \n\n" +
            "**onboarding 이 null 이면** [4] 지난 대화를 불러와 바로 이어 가면 됩니다.   \n" +
            "exampleQuestions 는 입력창 위 예시 질문입니다.")
    public CustomResponse<AiChatEntryResponse> enter(
            @AuthenticationPrincipal AuthUserDetails authUser
    ) {
        return aiChatEntryUseCase.enter(authUser.getUserId());
    }

    @GetMapping("/settings")
    @Operation(summary = "[2] 챗봇 설정 조회", description = "설정 화면에서 호출해주세요.   \n" +
            "adultSelectable 이 false 면(성인 인증 전 · 만료) 19금 토글을 끈 채 비활성화해주세요.")
    public CustomResponse<AiChatSettingResponse> findSetting(
            @AuthenticationPrincipal AuthUserDetails authUser
    ) {
        return aiChatSettingUseCase.find(authUser.getUserId());
    }

    @PutMapping("/settings")
    @Operation(summary = "[3] 챗봇 설정 저장", description = "온보딩 마지막 단계와 설정 화면이 같이 씁니다.   \n" +
            "- 온보딩에서 저장할 때만 onboardingVersion 을 넣어주세요. 온보딩 말풍선과 고른 답이 지난 대화 맨 앞에 남고, 다음 진입부터 onboarding 이 null 입니다   \n" +
            "- 설정 화면에서는 onboardingVersion · preferredWorksId 를 비워주세요. 서재 작품은 온보딩에서만 정합니다   \n" +
            "- 서재에 없는 preferredWorksId 는 400 (AI_CHAT_ERROR_006)   \n" +
            "- 성인 인증 전인데 adultEnabled 를 true 로 보내면 403 (ADULT_VERIFICATION_ERROR_008)   \n" +
            "- 만화(COMIC)는 고를 수 없습니다 (AI_CHAT_ERROR_001)")
    public CustomResponse<AiChatSettingResponse> saveSetting(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @Valid @RequestBody AiChatSettingRequest request
    ) {
        return aiChatSettingUseCase.save(authUser.getUserId(), request);
    }

    @GetMapping("/messages")
    @Operation(summary = "[4] 지난 대화", description = "진입 후 onboarding 이 null 이면 호출해주세요. 최근 size 개를 오래된 순으로 줍니다.   \n" +
            "위로 스크롤하면 messages 맨 앞 messageId 를 before 로 넣어 다시 부릅니다. hasNext 가 false 면 끝입니다.   \n" +
            "챗봇 답변은 status 로 화면을 고릅니다 (질문 보내기 API 설명 참고). 온보딩 기록은 type ONBOARDING 입니다.   \n" +
            "myFeedbacks 로 카드의 도움이 됐어요 · 아니에요 버튼 상태를 그립니다.")
    public CustomResponse<AiChatMessagesResponse> findMessages(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @RequestParam(required = false) Long before,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size
    ) {
        return aiChatHistoryUseCase.findMessages(authUser.getUserId(), before, size);
    }

    @PutMapping("/messages/{messageId}/works/{workId}/feedback")
    @Operation(summary = "[5] 결과 카드 피드백", description = "카드의 도움이 됐어요 · 아니에요를 누르면 호출해주세요. 다시 누르면 값이 바뀝니다.   \n" +
            "- 내 대화의 챗봇 답변이 아니면 404 (AI_CHAT_ERROR_007)   \n" +
            "- 그 답변에서 추천하지 않은 작품이면 400 (AI_CHAT_ERROR_008)")
    public CustomResponse<Void> saveFeedback(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @PathVariable Long messageId,
            @PathVariable Long workId,
            @Valid @RequestBody AiChatFeedbackRequest request
    ) {
        return aiChatFeedbackUseCase.saveFeedback(authUser.getUserId(), messageId, workId, request);
    }

    @DeleteMapping("/messages/{messageId}/works/{workId}/feedback")
    @Operation(summary = "[6] 결과 카드 피드백 취소", description = "누른 버튼을 다시 눌러 끄면 호출해주세요. 누른 적 없어도 성공입니다.")
    public CustomResponse<Void> deleteFeedback(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @PathVariable Long messageId,
            @PathVariable Long workId
    ) {
        return aiChatFeedbackUseCase.deleteFeedback(authUser.getUserId(), messageId, workId);
    }

    @PostMapping("/messages/{messageId}/reports")
    @Operation(summary = "[7] 답변 신고", description = "답변 또는 카드를 신고합니다. 카드 신고면 workId 를 넣고, 답변 전체 신고면 비워주세요.   \n" +
            "- 사유 선택지 문구는 기획 확인 전 임시입니다   \n" +
            "- 같은 답변 · 작품을 다시 신고하면 409 (AI_CHAT_ERROR_009)   \n" +
            "- 내 대화의 챗봇 답변이 아니면 404 (AI_CHAT_ERROR_007), 그 답변에 없는 작품이면 400 (AI_CHAT_ERROR_008)")
    public CustomResponse<Void> report(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @PathVariable Long messageId,
            @Valid @RequestBody AiChatReportRequest request
    ) {
        return aiChatFeedbackUseCase.report(authUser.getUserId(), messageId, request);
    }
}
