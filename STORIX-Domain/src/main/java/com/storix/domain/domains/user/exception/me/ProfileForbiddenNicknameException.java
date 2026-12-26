package com.storix.domain.domains.user.exception.me;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ProfileForbiddenNicknameException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new ProfileForbiddenNicknameException();

    private ProfileForbiddenNicknameException() { super(ErrorCode.PROFILE_FORBIDDEN_NICKNAME); }
}
