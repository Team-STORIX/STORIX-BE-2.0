package com.storix.domain.domains.event.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class BannerNotFoundException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new BannerNotFoundException();

    private BannerNotFoundException() { super(ErrorCode.EVENT_BANNER_NOT_FOUND); }
}
