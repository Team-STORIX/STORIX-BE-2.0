package com.storix.api.domain.aichat.controller;

import com.storix.api.domain.aichat.controller.dto.AiChatTesterSearchRequest;
import com.storix.api.domain.aichat.usecase.AiChatTestUseCase;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.user.adaptor.AuthUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai/chat/tester")
@RequiredArgsConstructor
@Profile({"local", "dev"})
@Tag(name = "AI 작품 검색", description = "AI 작품 검색 API")
public class AiChatTestController {

    private final AiChatTestUseCase aiChatTestUseCase;

    @PostMapping("/reset")
    @Operation(summary = "[테스터] 처음 상태로 되돌리기", description = "내 대화 기록 · 챗봇 설정을 전부 지웁니다.   \n" +
            "다음 진입부터 온보딩이 다시 나옵니다. 로그인한 본인 데이터만 지웁니다.   \n" +
            "prod 에는 등록되지 않습니다.")
    public CustomResponse<Void> reset(
            @AuthenticationPrincipal AuthUserDetails authUser
    ) {
        return aiChatTestUseCase.reset(authUser.getUserId());
    }

    @PostMapping(value = "/search/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "[테스터] AI 검색 원본 스트림", description = """
            평가 스크립트용. AI 서버 검색 요청과 같은 question · policy · context 를 받아 AI 서버 SSE 를 가공 없이 그대로 돌려줍니다.
            - policy · context 는 받은 값 그대로 넘깁니다. 계정 설정 · 성인 인증 · 서재 · 대화로 덮지 않습니다
            - 질문 · 답변 저장, 사용 횟수, 지표에 남기지 않습니다. 작품 거르기 · 카드 채우기도 하지 않습니다
            - AI 서버가 2xx 가 아니면 그 상태 코드와 본문을 그대로 돌려줍니다
            - X-Trace-Id 를 보내면 AI 서버 로그에 같은 값으로 남습니다
            TESTER 만 부를 수 있고 prod 에는 등록되지 않습니다.""")
    public ResponseEntity<?> searchStream(
            @AuthenticationPrincipal AuthUserDetails authUser,
            @Valid @RequestBody AiChatTesterSearchRequest request
    ) {
        return aiChatTestUseCase.search(authUser.getUserId(), request);
    }
}
