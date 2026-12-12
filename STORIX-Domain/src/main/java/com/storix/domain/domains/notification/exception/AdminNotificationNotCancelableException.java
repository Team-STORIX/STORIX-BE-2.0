package com.storix.domain.domains.notification.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AdminNotificationNotCancelableException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AdminNotificationNotCancelableException();

    private AdminNotificationNotCancelableException() { super(ErrorCode.ADMIN_NOTIFICATION_NOT_CANCELABLE); }
}
