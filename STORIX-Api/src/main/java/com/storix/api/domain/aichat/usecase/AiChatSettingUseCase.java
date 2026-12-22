package com.storix.api.domain.aichat.usecase;

import com.storix.api.domain.aichat.controller.dto.AiChatSettingRequest;
import com.storix.api.domain.aichat.controller.dto.AiChatSettingResponse;
import com.storix.api.domain.aichat.helper.AiChatOnboardingHelper;
import com.storix.common.annotation.UseCase;
import com.storix.common.code.SuccessCode;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.adultverification.domain.AdultVerificationState;
import com.storix.domain.domains.adultverification.exception.NotAdultVerifiedException;
import com.storix.domain.domains.adultverification.service.AdultVerificationService;
import com.storix.domain.domains.aichat.dto.AiChatSettingInfo;
import com.storix.domain.domains.aichat.exception.AiChatPreferredWorksNotInLibraryException;
import com.storix.domain.domains.aichat.service.AiChatSettingService;
import com.storix.domain.domains.library.service.LibraryService;
import com.storix.domain.domains.works.dto.WorksCardInfo;
import com.storix.domain.domains.works.service.WorksCardService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Set;

@UseCase
@RequiredArgsConstructor
public class AiChatSettingUseCase {

    private final AiChatSettingService aiChatSettingService;
    private final AdultVerificationService adultVerificationService;
    private final LibraryService libraryService;
    private final WorksCardService worksCardService;

    public CustomResponse<AiChatSettingResponse> find(Long userId) {
        AiChatSettingInfo setting = aiChatSettingService.find(userId);
        boolean adultVerified = adultVerificationService.getStatus(userId).state() == AdultVerificationState.VERIFIED;

        return CustomResponse.onSuccess(SuccessCode.AI_CHAT_SETTING_LOAD_SUCCESS,
                AiChatSettingResponse.of(setting, adultVerified));
    }

    public CustomResponse<AiChatSettingResponse> save(Long userId, AiChatSettingRequest request) {
        boolean adultVerified = adultVerificationService.getStatus(userId).state() == AdultVerificationState.VERIFIED;
        if (request.adultEnabled() && !adultVerified) {
            throw NotAdultVerifiedException.EXCEPTION;
        }
        boolean onboarding = request.onboardingVersion() != null;
        if (onboarding) {
            AiChatOnboardingHelper.requireCurrentVersion(request.onboardingVersion());
        }

        // 서재 작품은 온보딩에서만 저장. 설정 화면 값은 무시
        List<Long> libraryWorksIds = onboarding ? libraryService.findLibraryWorksIds(userId) : List.of();
        Long preferredWorksId = onboarding ? request.preferredWorksId() : null;
        WorksCardInfo preferredCard = preferredWorksId == null ? null
                : worksCardService.findCards(List.of(preferredWorksId)).get(preferredWorksId);
        if (preferredWorksId != null && (!libraryWorksIds.contains(preferredWorksId) || preferredCard == null)) {
            throw AiChatPreferredWorksNotInLibraryException.EXCEPTION;
        }
        String preferredWorksName = preferredCard == null ? null : preferredCard.worksName();

        AiChatSettingInfo saved = aiChatSettingService.save(userId, request.adultEnabled(),
                Set.copyOf(request.worksTypes()), request.onboardingVersion(), preferredWorksId,
                AiChatOnboardingHelper.transcript(adultVerified, request.adultEnabled(), request.worksTypes(),
                        !libraryWorksIds.isEmpty(), preferredWorksName));

        return CustomResponse.onSuccess(SuccessCode.AI_CHAT_SETTING_SAVE_SUCCESS,
                AiChatSettingResponse.of(saved, adultVerified));
    }
}
