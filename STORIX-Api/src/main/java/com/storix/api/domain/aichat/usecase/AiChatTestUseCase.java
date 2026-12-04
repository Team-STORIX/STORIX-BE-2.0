package com.storix.api.domain.aichat.usecase;

import com.storix.api.domain.aichat.controller.dto.AiChatTesterSearchRequest;
import com.storix.api.domain.aichat.helper.AiChatTesterSearchHelper;
import com.storix.common.annotation.UseCase;
import com.storix.common.code.SuccessCode;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.aichat.service.AiChatResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;

@UseCase
@RequiredArgsConstructor
@Profile({"local", "dev"})
public class AiChatTestUseCase {

    private final AiChatResetService aiChatResetService;
    private final AiChatTesterSearchHelper aiChatTesterSearchHelper;

    public CustomResponse<Void> reset(Long userId) {
        aiChatResetService.reset(userId);

        return CustomResponse.onSuccess(SuccessCode.AI_CHAT_RESET_SUCCESS);
    }

    public ResponseEntity<?> search(Long userId, AiChatTesterSearchRequest request) {
        return aiChatTesterSearchHelper.search(userId, request);
    }
}
