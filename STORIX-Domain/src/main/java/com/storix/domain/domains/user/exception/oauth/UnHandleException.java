package com.storix.domain.domains.user.exception.oauth;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class UnHandleException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new UnHandleException();

    private UnHandleException() { super(ErrorCode.OAUTH_ERROR_RESPONSE_UNREADABLE); }
}