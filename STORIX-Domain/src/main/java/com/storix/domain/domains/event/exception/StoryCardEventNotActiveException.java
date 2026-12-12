package com.storix.domain.domains.event.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class StoryCardEventNotActiveException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new StoryCardEventNotActiveException();

    private StoryCardEventNotActiveException() { super(ErrorCode.STORY_CARD_EVENT_NOT_ACTIVE); }
}
