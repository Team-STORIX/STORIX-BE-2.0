package com.storix.api.domain.aichat.helper;

import com.storix.api.domain.aichat.controller.dto.AiChatDoneDebug;
import com.storix.api.domain.aichat.controller.dto.AiChatErrorDebug;
import com.storix.api.domain.aichat.controller.dto.AiChatRawWork;
import com.storix.api.domain.aichat.controller.dto.AiChatWorksDebug;
import com.storix.domain.domains.aichat.domain.AiChatAnswerStatus;

import java.util.ArrayList;
import java.util.List;

class RecordingAnswerSink implements AiChatAnswerSink {

    final List<String> events = new ArrayList<>();

    @Override
    public void progress(String step, String message) {
        events.add("progress:" + step + ":" + message);
    }

    @Override
    public void token(String text) {
        events.add("token:" + text);
    }

    @Override
    public void works(List<AiChatRawWork> works, String pipelineVersion, AiChatWorksDebug debug) {
        events.add("works:" + pipelineVersion + ":" + works.stream().map(w -> w.rank() + "=" + w.workId()).toList()
                + ":candidates=" + debug.candidateWorkIds() + ":raw=" + debug.rawRecommendedWorkIds());
    }

    @Override
    public void done(AiChatAnswerStatus status, AiChatDoneDebug debug) {
        events.add("done:" + status + ":elapsedMs=" + debug.elapsedMs() + ":usage=" + debug.usage());
    }

    @Override
    public void error(String code, String message, AiChatErrorDebug debug) {
        events.add("error:" + code + ":" + message + (debug.usage().isEmpty() ? "" : ":usage=" + debug.usage()));
    }
}
