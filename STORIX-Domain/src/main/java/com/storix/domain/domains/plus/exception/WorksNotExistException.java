
package com.storix.domain.domains.plus.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class WorksNotExistException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new WorksNotExistException();

    private WorksNotExistException() { super(ErrorCode.PLUS_WORKS_NOT_EXIST); }
}
