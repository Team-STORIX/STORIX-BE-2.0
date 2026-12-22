package com.storix.domain.domains.aichat.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AiChatAlreadyReportedException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AiChatAlreadyReportedException();

    private AiChatAlreadyReportedException() { super(ErrorCode.AI_CHAT_ALREADY_REPORTED); }
}
