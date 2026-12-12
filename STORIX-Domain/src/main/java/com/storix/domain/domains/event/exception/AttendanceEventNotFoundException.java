package com.storix.domain.domains.event.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AttendanceEventNotFoundException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AttendanceEventNotFoundException();

    private AttendanceEventNotFoundException() { super(ErrorCode.ATTENDANCE_EVENT_NOT_FOUND); }
}
