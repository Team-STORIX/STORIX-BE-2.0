package com.storix.domain.domains.aichat.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AiChatWorksNotInAnswerException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AiChatWorksNotInAnswerException();

    private AiChatWorksNotInAnswerException() { super(ErrorCode.AI_CHAT_WORKS_NOT_IN_ANSWER); }
}
