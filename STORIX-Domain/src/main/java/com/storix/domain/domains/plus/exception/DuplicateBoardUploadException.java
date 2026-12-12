

package com.storix.domain.domains.plus.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class DuplicateBoardUploadException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new DuplicateBoardUploadException();

    private DuplicateBoardUploadException() { super(ErrorCode.PLUS_DUPLICATE_BOARD_UPLOAD); }
}
