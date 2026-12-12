
package com.storix.domain.domains.plus.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class InvalidRatingException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new InvalidRatingException();

    private InvalidRatingException() { super(ErrorCode.PLUS_INVALID_RATING); }
}
