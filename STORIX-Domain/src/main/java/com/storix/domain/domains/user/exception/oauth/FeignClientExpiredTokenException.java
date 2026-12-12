package com.storix.domain.domains.user.exception.oauth;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class FeignClientExpiredTokenException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new FeignClientExpiredTokenException();

    private FeignClientExpiredTokenException() { super(ErrorCode.OTHER_SERVER_EXPIRED_TOKEN); }
}