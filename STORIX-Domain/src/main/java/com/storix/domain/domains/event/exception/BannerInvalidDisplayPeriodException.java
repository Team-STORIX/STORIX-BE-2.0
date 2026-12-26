package com.storix.domain.domains.event.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class BannerInvalidDisplayPeriodException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new BannerInvalidDisplayPeriodException();

    private BannerInvalidDisplayPeriodException() { super(ErrorCode.EVENT_BANNER_INVALID_DISPLAY_PERIOD); }
}
