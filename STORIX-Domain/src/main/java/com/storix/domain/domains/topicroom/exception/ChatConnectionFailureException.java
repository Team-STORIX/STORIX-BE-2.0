package com.storix.domain.domains.topicroom.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ChatConnectionFailureException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new ChatConnectionFailureException();

    private ChatConnectionFailureException() { super(ErrorCode.CHAT_CONNECTION_ERROR); }
}
