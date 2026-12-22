package com.storix.domain.domains.aichat.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AiChatReportReason {

    WRONG_INFO("정보가 틀려요"),
    IRRELEVANT("질문과 상관없어요"),
    INAPPROPRIATE("부적절해요"),
    ETC("기타");

    private final String description;
}
