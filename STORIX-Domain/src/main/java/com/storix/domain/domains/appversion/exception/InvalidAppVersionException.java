package com.storix.domain.domains.appversion.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class InvalidAppVersionException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new InvalidAppVersionException();

    private InvalidAppVersionException() { super(ErrorCode.INVALID_APP_VERSION_FORMAT); }
}
