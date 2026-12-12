
package com.storix.domain.domains.plus.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class PlusImageNotExistException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new PlusImageNotExistException();

    private PlusImageNotExistException() { super(ErrorCode.PLUS_IMAGE_NOT_EXIST); }
}
