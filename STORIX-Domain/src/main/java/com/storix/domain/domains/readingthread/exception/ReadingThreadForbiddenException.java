package com.storix.domain.domains.readingthread.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ReadingThreadForbiddenException extends STORIXSingletonException {
    public static final STORIXCodeException EXCEPTION = new ReadingThreadForbiddenException();
    private ReadingThreadForbiddenException() { super(ErrorCode.READING_THREAD_FORBIDDEN); }
}
