package com.storix.domain.domains.feed.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class InvalidReviewRequestException extends STORIXSingletonException {

  public static final STORIXCodeException EXCEPTION = new InvalidReviewRequestException();

  private InvalidReviewRequestException() { super(ErrorCode.REVIEW_INVALID_REQUEST);}
}
