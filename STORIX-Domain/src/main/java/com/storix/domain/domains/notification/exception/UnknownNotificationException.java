package com.storix.domain.domains.notification.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class UnknownNotificationException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new UnknownNotificationException();

    private UnknownNotificationException() { super(ErrorCode.NOTIFICATION_NOT_FOUND); }
}
