package com.storix.domain.domains.report.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AlreadyProcessedReportCaseException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AlreadyProcessedReportCaseException();

    private AlreadyProcessedReportCaseException() {
        super(ErrorCode.REPORT_CASE_ALREADY_PROCESSED);
    }
}
