package com.storix.domain.domains.readingthread.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ReadingThreadNotFoundException extends STORIXSingletonException {
    public static final STORIXCodeException EXCEPTION = new ReadingThreadNotFoundException();
    private ReadingThreadNotFoundException() { super(ErrorCode.READING_THREAD_NOT_FOUND); }
}
