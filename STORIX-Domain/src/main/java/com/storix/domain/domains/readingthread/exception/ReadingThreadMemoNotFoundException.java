package com.storix.domain.domains.readingthread.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class ReadingThreadMemoNotFoundException extends STORIXSingletonException {
    public static final STORIXCodeException EXCEPTION = new ReadingThreadMemoNotFoundException();
    private ReadingThreadMemoNotFoundException() { super(ErrorCode.READING_THREAD_MEMO_NOT_FOUND); }
}
