package com.storix.domain.domains.user.exception.block;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class BlockedUserContentException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new BlockedUserContentException();

    private BlockedUserContentException() {
        super(ErrorCode.BLOCKED_USER_CONTENT);
    }
}
