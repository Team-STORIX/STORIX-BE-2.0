package com.storix.domain.domains.user.exception.token;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ExpiredRefreshTokenException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new ExpiredRefreshTokenException();

    private ExpiredRefreshTokenException() { super(ErrorCode.REFRESH_TOKEN_EXPIRED); }
}