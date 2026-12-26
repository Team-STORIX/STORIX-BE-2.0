package com.storix.domain.domains.aichat.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AiChatUnsupportedWorksTypeException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AiChatUnsupportedWorksTypeException();

    private AiChatUnsupportedWorksTypeException() { super(ErrorCode.AI_CHAT_UNSUPPORTED_WORKS_TYPE); }
}
