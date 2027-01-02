package com.storix.api.domain.aichat.controller;

import com.storix.api.domain.aichat.controller.dto.AiChatEntryResponse;
import com.storix.api.domain.aichat.controller.dto.AiChatFeedbackRequest;
import com.storix.api.domain.aichat.controller.dto.AiChatMessagesResponse;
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
            "**onboarding 이 있으면** steps 를 순서대로 토리 말풍선으로 보여 주세요.   \n" +
            "- 선택지는 하나만 고릅니다. 고른 label 을 사용자 말풍선으로 남기고, reply 가 있으면 토리 말풍선으로, imageKey 가 있으면 그 아래 설정 안내 이미지를 보여 줍니다   \n" +
            "- 이미지 없는 reply 뒤에는 다음 단계 message 를 같은 말풍선에 줄을 바꿔 이어 붙입니다 (예: \"좋다삐- 앞으로 웹툰 위주로 추천하겠다삐-\" + 줄바꿈 + \"위의 설정 톱니바퀴에서 …\")   \n" +
            "- showIf 가 있는 단계는 그 단계에서 그 value 를 골랐을 때만 보여 줍니다. ADULT_VERIFICATION 은 성인 인증 전 사용자가 ADULT 에서 \"true\" 를 골랐을 때만 나옵니다   \n" +
            "- action 이 ADULT_VERIFICATION 인 선택지(성인인증 하러가기)는 성인 인증 모달을 띄우고, 인증이 끝나면 reply 를 보여 줍니다. 인증하지 않고 돌아오면 ADULT_VERIFICATION 선택지를 다시 보여 주세요   \n" +
            "- 고른 값은 그때그때 [3] 챗봇 설정 저장으로 저장해도 됩니다. WORKS_TYPE · ADULT(인증 단계 포함)를 고른 직후 onboardingCompleted 없이 보내면 설정만 저장되고, 중간에 나가도 고른 값이 남습니다. 아직 안 고른 값은 지금 값(처음이면 worksTypes 빈 배열 · adultEnabled false)을 같이 보냅니다   \n" +
            "- 마지막 DONE 에서는 꼭 onboardingCompleted: true 로 한 번 더 보냅니다. 이때 완료로 기록되고 온보딩 말풍선이 지난 대화에 남습니다. DONE 전에 나가면 다음 진입 때 온보딩을 처음부터 다시 보여 줍니다   \n" +
            "- worksTypes: WEBTOON 이면 [\"WEBTOON\"], WEBNOVEL 이면 [\"WEBNOVEL\"], ANY(둘 다 좋아요)면 빈 배열   \n" +
            "- adultEnabled: ADULT \"true\" 를 고르고 성인 인증까지 됐으면 true, 그 밖(\"false\", 19금 작품은 제외해줘)은 false   \n" +
            "- 온보딩은 건너뛸 수 없습니다   \n\n" +
            "**onboarding 이 null 이면** 인사말과 exampleQuestions 칩이 있는 예시 질문 화면을 보여 주세요.   \n" +
            "- 칩 클릭 · 질문 전송 · '이전 대화기록 보기' 때 [4] 지난 대화를 불러 대화 화면으로 바꾸고, 새 질문 · 답변은 그 아래 이어 붙입니다   \n" +
            "exampleQuestions 는 예시 질문 칩입니다. 우선순위 순 최대 10개(개인 최애 장르 · 선호 해시태그 1위 · 전체 공통 8개)라, 앞에서부터 최대 5개를 놓고 2줄을 넘으면 뒤에서부터 빼주세요. 칩을 누르면 그 문장을 질문으로 보냅니다.")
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
    @Operation(summary = "[3] 챗봇 설정 저장", description = "온보딩과 설정 화면이 같이 씁니다. worksTypes · adultEnabled 는 매번 둘 다 보냅니다.   \n" +
            "- 온보딩 중간(선택지를 고를 때마다)과 설정 화면에서는 onboardingCompleted 를 빼거나 false 로 보내주세요. 설정만 저장됩니다   \n" +
            "- 온보딩 마지막 DONE 에서만 onboardingCompleted: true 로 보내주세요. 온보딩 말풍선과 고른 답이 지난 대화 맨 앞에 남고, 다음 진입부터 onboarding 이 null 입니다   \n" +
            "- 성인 인증 전인데 adultEnabled 를 true 로 보내면 403 (ADULT_VERIFICATION_ERROR_008)   \n" +
            "- 작품 유형은 웹툰(WEBTOON) · 웹소설(WEBNOVEL)만 고를 수 있습니다 (AI_CHAT_ERROR_001)")
    public CustomResponse<AiChatSettingResponse> saveSetting(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @Valid @RequestBody AiChatSettingRequest request
    ) {
        return aiChatSettingUseCase.save(authUser.getUserId(), request);
    }

    @GetMapping("/messages")
    @Operation(summary = "[4] 지난 대화", description = "예시 질문 화면에서 칩 클릭 · 질문 전송 · '이전 대화기록 보기' 때 호출해주세요. 최근 size 개를 오래된 순으로 줍니다.   \n" +
            "위로 스크롤하면 messages 맨 앞 messageId 를 before 로 넣어 다시 부릅니다. hasNext 가 false 면 끝입니다.   \n" +
            "챗봇 답변은 status 로 화면을 고릅니다 (질문 보내기 API 설명 참고). 온보딩 기록은 type ONBOARDING 입니다.   \n" +
            "myFeedbacks 로 카드의 도움이 됐어요 · 아니에요 버튼 상태를 그립니다.")
    public CustomResponse<AiChatMessagesResponse> findMessages(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @RequestParam(required = false) Long before,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size
    ) {
        return aiChatHistoryUseCase.findMessages(authUser.getUserId(), authUser.getRole(), before, size);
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
    @Operation(summary = "[7] 답변 신고", description = "챗봇 답변을 신고합니다. 본문은 없습니다.   \n" +
            "- 같은 답변을 다시 신고하면 409 (AI_CHAT_ERROR_009)   \n" +
            "- 내 대화의 챗봇 답변이 아니면 404 (AI_CHAT_ERROR_007)")
    public CustomResponse<Void> report(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @PathVariable Long messageId
    ) {
        return aiChatFeedbackUseCase.report(authUser.getUserId(), messageId);
    }
}
