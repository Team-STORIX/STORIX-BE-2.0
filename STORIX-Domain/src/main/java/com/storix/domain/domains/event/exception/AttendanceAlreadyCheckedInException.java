package com.storix.domain.domains.event.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AttendanceAlreadyCheckedInException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AttendanceAlreadyCheckedInException();

    private AttendanceAlreadyCheckedInException() { super(ErrorCode.ATTENDANCE_ALREADY_CHECKED_IN); }
}
