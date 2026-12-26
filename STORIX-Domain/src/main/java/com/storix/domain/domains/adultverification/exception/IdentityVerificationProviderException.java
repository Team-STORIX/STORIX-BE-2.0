package com.storix.domain.domains.adultverification.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class IdentityVerificationProviderException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new IdentityVerificationProviderException();

    private IdentityVerificationProviderException() { super(ErrorCode.ADULT_VERIFICATION_PROVIDER_ERROR); }
}
