package com.storix.infrastructure.external.notification.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class FcmSendFailedException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new FcmSendFailedException();

    private FcmSendFailedException() { super(ErrorCode.FCM_SEND_FAILED); }
}
