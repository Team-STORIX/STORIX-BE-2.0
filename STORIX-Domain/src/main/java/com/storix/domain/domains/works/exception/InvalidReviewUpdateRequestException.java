package com.storix.domain.domains.works.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class InvalidReviewUpdateRequestException extends STORIXSingletonException {

  public static final STORIXCodeException EXCEPTION = new InvalidReviewUpdateRequestException();

  private InvalidReviewUpdateRequestException() { super(ErrorCode.REVIEW_UPDATE_INVALID_REQUEST);}
}
