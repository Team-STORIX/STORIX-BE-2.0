package com.storix.domain.domains.aichat.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AiChatUsageLimitExceededException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AiChatUsageLimitExceededException();

    private AiChatUsageLimitExceededException() { super(ErrorCode.AI_CHAT_USAGE_LIMIT_EXCEEDED); }
}
