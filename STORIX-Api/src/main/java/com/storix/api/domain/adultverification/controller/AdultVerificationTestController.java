package com.storix.api.domain.adultverification.controller;

import com.storix.api.domain.adultverification.controller.dto.AdultVerificationStatusResponse;
import com.storix.api.domain.adultverification.usecase.AdultVerificationTestUseCase;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.user.adaptor.AuthUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/adult-verifications/tester")
@RequiredArgsConstructor
@Profile({"local", "dev"})
@Tag(name = "성인인증", description = "포트원 KG이니시스 통합인증 기반 성인인증 API")
public class AdultVerificationTestController {

    private final AdultVerificationTestUseCase adultVerificationTestUseCase;

    @PostMapping("/verify")
    @Operation(summary = "[테스터] 성인인증 완료 처리", description = "로그인한 본인을 포트원 본인인증 없이 성인인증 완료 상태로 만듭니다.   \n" +
            "만료일은 실제 인증과 같이 1년 뒤입니다. 이미 유효하면 그대로 둡니다. 해제는 reset 으로 합니다. prod 에는 등록되지 않습니다.")
    public CustomResponse<AdultVerificationStatusResponse> verify(@AuthenticationPrincipal AuthUserDetails authUser) {
        return adultVerificationTestUseCase.verify(authUser.getUserId());
    }

    @PostMapping("/reset")
    @Operation(summary = "[테스터] 성인인증 이력 삭제", description = "로그인한 본인의 성인인증 이력을 전부 삭제합니다.   \n" +
            "삭제된 건수를 반환합니다. prod 에는 등록되지 않습니다.")
    public CustomResponse<Integer> reset(@AuthenticationPrincipal AuthUserDetails authUser) {
        return adultVerificationTestUseCase.deleteHistory(authUser.getUserId());
    }
}
