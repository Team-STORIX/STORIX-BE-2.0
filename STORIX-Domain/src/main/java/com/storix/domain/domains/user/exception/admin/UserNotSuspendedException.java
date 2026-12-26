package com.storix.domain.domains.user.exception.admin;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class UserNotSuspendedException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new UserNotSuspendedException();

    private UserNotSuspendedException() {
        super(ErrorCode.USER_NOT_SUSPENDED);
    }
}
