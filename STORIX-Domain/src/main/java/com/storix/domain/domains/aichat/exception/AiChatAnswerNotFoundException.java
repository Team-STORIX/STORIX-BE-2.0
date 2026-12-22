package com.storix.domain.domains.aichat.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AiChatAnswerNotFoundException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AiChatAnswerNotFoundException();

    private AiChatAnswerNotFoundException() { super(ErrorCode.AI_CHAT_ANSWER_NOT_FOUND); }
}
