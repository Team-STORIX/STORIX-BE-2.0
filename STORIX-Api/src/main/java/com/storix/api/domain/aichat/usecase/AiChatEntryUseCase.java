package com.storix.api.domain.aichat.usecase;

import com.storix.api.domain.aichat.controller.dto.AiChatEntryResponse;
import com.storix.api.domain.aichat.helper.AiChatExampleQuestionHelper;
import com.storix.common.annotation.UseCase;
import com.storix.common.code.SuccessCode;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.adultverification.domain.AdultVerificationState;
import com.storix.domain.domains.adultverification.service.AdultVerificationService;
import com.storix.domain.domains.aichat.dto.AiChatSettingInfo;
import com.storix.domain.domains.aichat.service.AiChatSettingService;
import com.storix.domain.domains.genrescore.service.GenreScoreQueryService;
import com.storix.domain.domains.profile.service.ProfileFavoriteService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Objects;

@UseCase
@RequiredArgsConstructor
public class AiChatEntryUseCase {

    private final AiChatSettingService aiChatSettingService;
    private final AdultVerificationService adultVerificationService;
    private final GenreScoreQueryService genreScoreQueryService;
    private final ProfileFavoriteService profileFavoriteService;

    public CustomResponse<AiChatEntryResponse> enter(Long userId) {
        AiChatSettingInfo setting = aiChatSettingService.find(userId);
        boolean adultVerified = adultVerificationService.getStatus(userId).state() == AdultVerificationState.VERIFIED;

        // 프로필 선호 해시태그 (관심작품 태그 순위)
        List<String> favoriteTags = profileFavoriteService.findFavoriteHashtagsByUserId(userId).rankings().values().stream()
                .filter(Objects::nonNull)
                .toList();
        List<String> exampleQuestions = AiChatExampleQuestionHelper.build(
                genreScoreQueryService.getRawScores(userId),
                favoriteTags,
                adultVerified && setting.adultEnabled());

        return CustomResponse.onSuccess(
                SuccessCode.AI_CHAT_ENTRY_LOAD_SUCCESS,
                AiChatEntryResponse.of(setting, adultVerified, exampleQuestions));
    }
}
