package com.storix.domain.domains.user.exception.oauth;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class SlackInvalidSignatureException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new SlackInvalidSignatureException();

    private SlackInvalidSignatureException() { super(ErrorCode.SLACK_INVALID_SIGNATURE); }
}
