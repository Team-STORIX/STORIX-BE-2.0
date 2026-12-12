package com.storix.domain.domains.user.exception.me;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ProfileDuplicateNicknameException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new ProfileDuplicateNicknameException();

    private ProfileDuplicateNicknameException() { super(ErrorCode.PROFILE_DUPLICATE_NICKNAME); }
}