package com.storix.api.domain.aichat.helper;

import com.storix.api.domain.aichat.controller.dto.AiChatDoneDebug;
import com.storix.api.domain.aichat.controller.dto.AiChatRawWork;
import com.storix.api.domain.aichat.controller.dto.AiChatWorksDebug;
import com.storix.domain.domains.aichat.domain.AiChatAnswerStatus;

import java.util.List;

public interface AiChatAnswerSink {

    // 순서: progress → token 여러 번 → works → done. 실패하면 error
    void progress(String step, String message);

    void token(String text);

    // debug 는 거르기 전 원본. 보낼지는 받는 쪽이 정한다
    void works(List<AiChatRawWork> works, String pipelineVersion, AiChatWorksDebug debug);

    // debug 는 AI 서버 처리 시간 · 사용량. 보낼지는 받는 쪽이 정한다
    void done(AiChatAnswerStatus status, AiChatDoneDebug debug);

    void error(String code, String message);
}
