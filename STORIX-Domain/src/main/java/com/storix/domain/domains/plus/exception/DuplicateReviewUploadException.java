


package com.storix.domain.domains.plus.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class DuplicateReviewUploadException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new DuplicateReviewUploadException();

    private DuplicateReviewUploadException() { super(ErrorCode.PLUS_DUPLICATE_REVIEW_UPLOAD); }
}
