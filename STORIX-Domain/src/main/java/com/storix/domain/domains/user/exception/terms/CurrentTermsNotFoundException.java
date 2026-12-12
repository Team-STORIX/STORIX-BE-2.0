package com.storix.domain.domains.user.exception.terms;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class CurrentTermsNotFoundException extends STORIXSingletonException {

    public static final STORIXCodeException EXCEPTION = new CurrentTermsNotFoundException();

    private CurrentTermsNotFoundException() { super(ErrorCode.CURRENT_TERMS_NOT_FOUND); }
}
