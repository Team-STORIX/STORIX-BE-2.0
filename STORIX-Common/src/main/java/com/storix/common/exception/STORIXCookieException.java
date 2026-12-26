package com.storix.common.exception;

import com.storix.common.code.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class STORIXCookieException extends RuntimeException {
    public ErrorCode errorCode;

    // 싱글톤으로만 써서 스택을 남기지 않음. 이유는 STORIXSingletonException 과 같음
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
