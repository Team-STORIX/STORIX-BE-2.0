package com.storix.api.domain.aichat.usecase;

import com.storix.api.domain.aichat.controller.dto.AiChatEntryResponse;
import com.storix.api.domain.aichat.helper.AiChatOnboardingHelper;
import com.storix.common.annotation.UseCase;
import com.storix.common.code.SuccessCode;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.adultverification.domain.AdultVerificationState;
import com.storix.domain.domains.adultverification.service.AdultVerificationService;
import com.storix.domain.domains.aichat.dto.AiChatSettingInfo;
import com.storix.domain.domains.aichat.service.AiChatSettingService;
import com.storix.domain.domains.library.service.LibraryService;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class AiChatEntryUseCase {

    private final AiChatSettingService aiChatSettingService;
    private final AdultVerificationService adultVerificationService;
    private final LibraryService libraryService;

    public CustomResponse<AiChatEntryResponse> enter(Long userId) {
        AiChatSettingInfo setting = aiChatSettingService.find(userId);
        boolean adultVerified = adultVerificationService.getStatus(userId).state() == AdultVerificationState.VERIFIED;
        // 서재는 온보딩을 보여 줄 때만 본다
        boolean hasLibrary = !setting.hasSeenOnboarding(AiChatOnboardingHelper.VERSION)
                && !libraryService.findLibraryWorksIds(userId).isEmpty();

        return CustomResponse.onSuccess(
                SuccessCode.AI_CHAT_ENTRY_LOAD_SUCCESS,
                AiChatEntryResponse.of(setting, adultVerified, hasLibrary));
    }
}
