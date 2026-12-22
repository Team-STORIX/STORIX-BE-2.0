package com.storix.api.domain.aichat.usecase;

import com.storix.api.domain.aichat.controller.dto.AiChatFeedbackRequest;
import com.storix.api.domain.aichat.controller.dto.AiChatReportRequest;
import com.storix.api.domain.aichat.helper.AiChatWorksJsonHelper;
import com.storix.common.annotation.UseCase;
import com.storix.common.code.SuccessCode;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.aichat.dto.AiChatMessageInfo;
import com.storix.domain.domains.aichat.service.AiChatFeedbackService;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class AiChatFeedbackUseCase {

    private final AiChatFeedbackService aiChatFeedbackService;
    private final AiChatWorksJsonHelper aiChatWorksJsonHelper;

    public CustomResponse<Void> saveFeedback(Long userId, Long messageId, Long workId, AiChatFeedbackRequest request) {
        AiChatMessageInfo answer = aiChatFeedbackService.findAnswer(userId, messageId);
        aiChatWorksJsonHelper.requireWork(answer, workId);
        aiChatFeedbackService.saveFeedback(userId, messageId, workId, request.feedback());
        return CustomResponse.onSuccess(SuccessCode.AI_CHAT_FEEDBACK_SAVE_SUCCESS);
    }

    public CustomResponse<Void> deleteFeedback(Long userId, Long messageId, Long workId) {
        aiChatFeedbackService.deleteFeedback(userId, messageId, workId);
        return CustomResponse.onSuccess(SuccessCode.AI_CHAT_FEEDBACK_DELETE_SUCCESS);
    }

    public CustomResponse<Void> report(Long userId, Long messageId, AiChatReportRequest request) {
        AiChatMessageInfo answer = aiChatFeedbackService.findAnswer(userId, messageId);
        if (request.workId() != null) {
            aiChatWorksJsonHelper.requireWork(answer, request.workId());
        }
        aiChatFeedbackService.report(userId, messageId, request.workId(), request.reason(), request.detail());
        return CustomResponse.onSuccess(SuccessCode.AI_CHAT_REPORT_SUCCESS);
    }
}
