package com.storix.domain.domains.user.exception.token;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ExpiredTokenException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new ExpiredTokenException();

    private ExpiredTokenException() { super(ErrorCode.TOKEN_EXPIRED); }
}