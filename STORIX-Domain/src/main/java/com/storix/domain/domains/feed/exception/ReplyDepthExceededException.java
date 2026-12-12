package com.storix.domain.domains.feed.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ReplyDepthExceededException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new ReplyDepthExceededException();

    private ReplyDepthExceededException() { super(ErrorCode.REPLY_DEPTH_EXCEEDED); }
}
