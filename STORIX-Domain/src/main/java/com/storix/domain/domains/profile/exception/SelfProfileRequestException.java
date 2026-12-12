package com.storix.domain.domains.profile.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class SelfProfileRequestException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new SelfProfileRequestException();

    private SelfProfileRequestException() {
        super(ErrorCode.PROFILE_SELF_REQUEST);
    }
}
