package com.storix.api.domain.adultverification.usecase;

import com.storix.api.domain.adultverification.controller.dto.AdultVerificationStatusResponse;
import com.storix.common.annotation.UseCase;
import com.storix.common.code.SuccessCode;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.adultverification.service.AdultVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;

@UseCase
@RequiredArgsConstructor
@Profile({"local", "dev"})
public class AdultVerificationTestUseCase {

    private final AdultVerificationService adultVerificationService;

    public CustomResponse<AdultVerificationStatusResponse> verify(Long userId) {
        return CustomResponse.onSuccess(
                SuccessCode.ADULT_VERIFICATION_CONFIRM_SUCCESS,
                AdultVerificationStatusResponse.of(userId, adultVerificationService.verifyForTester(userId)));
    }

    public CustomResponse<Integer> deleteHistory(Long userId) {
        int deleted = adultVerificationService.deleteHistory(userId);

        return CustomResponse.onSuccess(SuccessCode.ADULT_VERIFICATION_RESET_SUCCESS, deleted);
    }
}
