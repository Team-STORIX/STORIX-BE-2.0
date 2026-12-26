
package com.storix.domain.domains.user.exception.auth;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ForbiddenApproachException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new ForbiddenApproachException();

    private ForbiddenApproachException() { super(ErrorCode.FORBIDDEN_APPROACH); }
}