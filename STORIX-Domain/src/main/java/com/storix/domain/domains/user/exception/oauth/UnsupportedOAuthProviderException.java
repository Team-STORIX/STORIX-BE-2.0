package com.storix.domain.domains.user.exception.oauth;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class UnsupportedOAuthProviderException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new UnsupportedOAuthProviderException();

    private UnsupportedOAuthProviderException() { super(ErrorCode.UNSUPPORTED_OAUTH_PROVIDER); }
}
