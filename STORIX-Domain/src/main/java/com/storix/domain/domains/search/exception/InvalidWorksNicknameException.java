package com.storix.domain.domains.search.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class InvalidWorksNicknameException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new InvalidWorksNicknameException();
    private InvalidWorksNicknameException() { super(ErrorCode.INVALID_WORKS_NICKNAME); }
}
