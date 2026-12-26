package com.storix.domain.domains.feed.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class TodayFeedNotFoundException extends STORIXSingletonException {

  public static final STORIXCodeException EXCEPTION = new TodayFeedNotFoundException();

  private TodayFeedNotFoundException() { super(ErrorCode.TODAY_FEED_NOT_FOUND);}
}
