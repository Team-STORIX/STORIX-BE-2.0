package com.storix.domain.domains.aichat.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AiChatPreferredWorksNotInLibraryException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AiChatPreferredWorksNotInLibraryException();

    private AiChatPreferredWorksNotInLibraryException() { super(ErrorCode.AI_CHAT_PREFERRED_WORKS_NOT_IN_LIBRARY); }
}
