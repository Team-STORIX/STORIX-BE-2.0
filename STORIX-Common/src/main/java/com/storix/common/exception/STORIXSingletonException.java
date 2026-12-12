package com.storix.common.exception;

import com.storix.common.code.ErrorCode;

// 싱글톤 예외 부모. 스택이 던진 곳이 아니라 클래스 로딩 시점이라 남기지 않음
public abstract class STORIXSingletonException extends STORIXCodeException {

    protected STORIXSingletonException(ErrorCode errorCode) {
        super(errorCode);
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
