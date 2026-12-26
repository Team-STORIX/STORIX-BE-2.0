package com.storix.domain.domains.adultverification.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class MissingBirthDateException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new MissingBirthDateException();

    private MissingBirthDateException() { super(ErrorCode.ADULT_VERIFICATION_BIRTH_DATE_MISSING); }
}
