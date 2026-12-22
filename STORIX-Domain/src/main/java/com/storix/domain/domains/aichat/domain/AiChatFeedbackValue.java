package com.storix.domain.domains.aichat.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AiChatFeedbackValue {

    HELPFUL("도움이 됐어요"),
    NOT_HELPFUL("아니에요");

    private final String description;
}
