
package com.storix.domain.domains.plus.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class WorksIdNotExistException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new WorksIdNotExistException();

    private WorksIdNotExistException() { super(ErrorCode.PLUS_WORKS_ID_NOT_EXIST); }
}
