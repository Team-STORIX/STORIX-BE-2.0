package com.storix.api.global;

import com.storix.api.domain.user.helper.CookieHelper;
import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@DisplayName("[트레이싱] 처리된 예외를 구간에 기록")
class GlobalExceptionHandlerTraceTest {

    private final Tracer tracer = mock(Tracer.class);
    private final Span span = mock(Span.class);
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler(mock(CookieHelper.class), tracer);

    @BeforeEach
    void currentSpan() {
        given(tracer.currentSpan()).willReturn(span);
    }

    @Test
    @DisplayName("4xx 는 에러 코드만 붙이고 에러로 표시하지 않는다")
    void tagsClientError() {
        handler.STORIXCodeExceptionHandler(new STORIXCodeException(ErrorCode.INVALID_APP_VERSION_FORMAT));

        verify(span).tag("error.code", ErrorCode.INVALID_APP_VERSION_FORMAT.getCode());
        verify(span, never()).error(any());
    }

    @Test
    @DisplayName("5xx 는 에러 코드를 붙이고 구간을 에러로 표시한다")
    void marksServerError() {
        STORIXCodeException ex = new STORIXCodeException(ErrorCode.INTERNAL_SERVER_ERROR);

        handler.STORIXCodeExceptionHandler(ex);

        verify(span).tag("error.code", ErrorCode.INTERNAL_SERVER_ERROR.getCode());
        verify(span).error(ex);
    }

    @Test
    @DisplayName("예상 못 한 예외는 구간을 에러로 표시한다")
    void marksUnhandled() {
        RuntimeException ex = new RuntimeException("boom");

        handler.handleAll(ex);

        verify(span).tag("error.code", ErrorCode.UNHANDLED_ERROR.getCode());
        verify(span).error(ex);
    }

    @Test
    @DisplayName("트레이싱이 꺼져 있어도 응답은 그대로 나간다")
    void worksWithoutSpan() {
        given(tracer.currentSpan()).willReturn(null);

        handler.handleAll(new RuntimeException("boom"));

        verify(span, never()).tag(any(String.class), any(String.class));
    }
}
