package com.storix.domain.domains.notification.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class UnknownNotificationSettingException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new UnknownNotificationSettingException();

    private UnknownNotificationSettingException() { super(ErrorCode.NOTIFICATION_SETTING_NOT_FOUND); }
}
