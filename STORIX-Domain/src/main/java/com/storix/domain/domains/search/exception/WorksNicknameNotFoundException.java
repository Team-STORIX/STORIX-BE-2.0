package com.storix.domain.domains.search.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class WorksNicknameNotFoundException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new WorksNicknameNotFoundException();
    private WorksNicknameNotFoundException() { super(ErrorCode.WORKS_NICKNAME_NOT_FOUND); }
}
