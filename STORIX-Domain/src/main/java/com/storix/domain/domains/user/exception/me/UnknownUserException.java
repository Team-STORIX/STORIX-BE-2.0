package com.storix.domain.domains.user.exception.me;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class UnknownUserException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new UnknownUserException();

    private UnknownUserException() { super(ErrorCode.USER_NOT_FOUND); }
}