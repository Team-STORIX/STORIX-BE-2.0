package com.storix.domain.domains.feed.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class DuplicateFeedReportException extends STORIXSingletonException {

  public static final STORIXCodeException EXCEPTION = new DuplicateFeedReportException();

  private DuplicateFeedReportException() { super(ErrorCode.DUPLICATE_FEED_USER_REPORT);}
}
