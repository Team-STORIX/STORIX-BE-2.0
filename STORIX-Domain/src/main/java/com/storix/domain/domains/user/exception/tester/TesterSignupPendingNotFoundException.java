package com.storix.domain.domains.user.exception.tester;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class TesterSignupPendingNotFoundException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new TesterSignupPendingNotFoundException();

    private TesterSignupPendingNotFoundException() { super(ErrorCode.TESTER_SIGNUP_PENDING_NOT_FOUND); }
}
