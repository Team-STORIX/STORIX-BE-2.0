package com.storix.domain.domains.notification.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class UnauthorizedNotificationException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new UnauthorizedNotificationException();

    private UnauthorizedNotificationException() { super(ErrorCode.NOTIFICATION_UNAUTHORIZED); }

}
