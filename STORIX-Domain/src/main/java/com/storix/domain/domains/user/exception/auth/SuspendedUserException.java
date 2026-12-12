package com.storix.domain.domains.user.exception.auth;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class SuspendedUserException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new SuspendedUserException();

    private SuspendedUserException() {
        super(ErrorCode.SUSPENDED_USER);
    }
}
