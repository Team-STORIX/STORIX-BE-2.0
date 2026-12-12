package com.storix.domain.domains.report.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class UnknownReportCaseException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new UnknownReportCaseException();

    private UnknownReportCaseException() {
        super(ErrorCode.UNKNOWN_REPORT_CASE);
    }
}
