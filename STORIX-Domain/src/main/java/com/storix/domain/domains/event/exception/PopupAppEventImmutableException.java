package com.storix.domain.domains.event.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class PopupAppEventImmutableException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new PopupAppEventImmutableException();

    private PopupAppEventImmutableException() { super(ErrorCode.EVENT_POPUP_APP_EVENT_IMMUTABLE); }
}
