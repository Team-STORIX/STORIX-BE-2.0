package com.storix.api.global;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.domain.domains.appversion.exception.InvalidAppVersionException;
import com.storix.domain.domains.user.exception.token.RefreshTokenNotExistException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("[예외] 싱글톤 예외 스택")
class SingletonExceptionStackTest {

    @Test
    @DisplayName("싱글톤 예외는 스택을 남기지 않는다")
    void singletonHasNoStackTrace() {
        assertThat(InvalidAppVersionException.EXCEPTION.getStackTrace()).isEmpty();
        assertThat(RefreshTokenNotExistException.EXCEPTION.getStackTrace()).isEmpty();
    }

    @Test
    @DisplayName("던질 때마다 만드는 예외는 스택을 남긴다")
    void newExceptionKeepsStackTrace() {
        assertThat(new STORIXCodeException(ErrorCode.INTERNAL_SERVER_ERROR).getStackTrace()).isNotEmpty();
    }
}
