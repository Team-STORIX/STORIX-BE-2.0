package com.storix.domain.domains.event.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class BannerAppEventImmutableException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new BannerAppEventImmutableException();

    private BannerAppEventImmutableException() { super(ErrorCode.EVENT_BANNER_APP_EVENT_IMMUTABLE); }
}
