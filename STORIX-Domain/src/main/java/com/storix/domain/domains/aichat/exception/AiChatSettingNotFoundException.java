package com.storix.domain.domains.aichat.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class AiChatSettingNotFoundException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new AiChatSettingNotFoundException();

    private AiChatSettingNotFoundException() { super(ErrorCode.AI_CHAT_SETTING_NOT_FOUND); }
}
