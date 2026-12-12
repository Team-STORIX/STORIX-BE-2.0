package com.storix.domain.domains.user.exception.admin;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AdminLoginFailedException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AdminLoginFailedException();

    private AdminLoginFailedException() { super(ErrorCode.ADMIN_LOGIN_FAILED); }
}
