package com.storix.api.global;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.storix.api.domain.user.helper.CookieHelper;
import com.storix.common.code.ErrorCode;
import com.storix.common.payload.ErrorResponse;
import com.storix.common.payload.FieldErrorResponse;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXDynamicException;
import com.storix.common.exception.STORIXCookieException;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.http.HttpMethod;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private static final String TRACE_ERROR_CODE = "error.code";

    private final CookieHelper cookieHelper;
    private final Tracer tracer;

    @ExceptionHandler(STORIXCodeException.class)
    public ResponseEntity<ErrorResponse> STORIXCodeExceptionHandler (STORIXCodeException ex) {

        ErrorCode errorCode = ex.getErrorCode();
        // 상세 사유는 4xx 일 때만 응답에 실음. 5xx 는 내부 사정이라 로그에만
        boolean withDetail = ex instanceof STORIXDynamicException && errorCode.getHttpStatus().is4xxClientError();
        ErrorResponse response = withDetail ? ErrorResponse.withDetail(errorCode, ex.getMessage()) : new ErrorResponse(errorCode);
        recordOnTrace(errorCode, ex);

        // 5xx 는 알림이 가도록 ERROR · 스택 · 상세 메시지
        if (errorCode.getHttpStatus().is5xxServerError()) {
            log.error(">>> [Http] 처리 실패 code={} status={} message={}",
                    errorCode.getCode(), errorCode.getHttpStatus().value(), ex.getMessage(), ex);
        } else if (ex instanceof STORIXDynamicException) {
            log.warn(">>> [Http] 처리 실패 code={} status={} message={}",
                    errorCode.getCode(), errorCode.getHttpStatus().value(), ex.getMessage());
        } else {
            warnFailure(errorCode);
        }

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(STORIXCookieException.class)
    public ResponseEntity<ErrorResponse> handleRefreshTokenNotExist(STORIXCookieException ex) {

        ErrorCode errorCode = ex.getErrorCode();
        ErrorResponse body = new ErrorResponse(errorCode);

        warnFailure(errorCode);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .headers(cookieHelper.deleteCookie())
                .body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException (MethodArgumentNotValidException e) {

        List<FieldErrorResponse> fieldErrors =
                e.getBindingResult().getFieldErrors().stream()
                        .map(fe -> new FieldErrorResponse(
                                fe.getField(),
                                fe.getRejectedValue(),
                                fe.getCode(),
                                fe.getDefaultMessage()
                        ))
                        .toList();

        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        ErrorResponse response = new ErrorResponse(errorCode, fieldErrors);

        warnFailure(errorCode, fieldErrors);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    /**
     * 파라미터에 제약이 붙은 컨트롤러 메서드는 @Valid 실패도 이 예외로 온다 (Spring 6.1+).
     * 핸들러가 없으면 폴백으로 떨어져 500 이 나가므로 검증 실패로 명확히 잡는다.
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleHandlerMethodValidationException(HandlerMethodValidationException e) {

        List<FieldErrorResponse> fieldErrors = e.getAllValidationResults().stream()
                .flatMap(result -> result instanceof ParameterErrors errors
                        ? errors.getFieldErrors().stream().map(GlobalExceptionHandler::toFieldError)
                        : result.getResolvableErrors().stream().map(error -> toFieldError(result, error)))
                .toList();

        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        ErrorResponse response = new ErrorResponse(errorCode, fieldErrors);

        warnFailure(errorCode, fieldErrors);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    private static FieldErrorResponse toFieldError(org.springframework.validation.FieldError fieldError) {
        return new FieldErrorResponse(
                fieldError.getField(),
                fieldError.getRejectedValue(),
                fieldError.getCode(),
                fieldError.getDefaultMessage()
        );
    }

    private static FieldErrorResponse toFieldError(ParameterValidationResult result, MessageSourceResolvable error) {
        String name = result.getMethodParameter().getParameterName();
        return new FieldErrorResponse(
                name != null ? name : "unknown",
                result.getArgument(),
                error.getCodes() != null && error.getCodes().length > 0 ? error.getCodes()[0] : null,
                error.getDefaultMessage()
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException e) {

        List<FieldErrorResponse> fieldErrors = e.getConstraintViolations().stream()
                .map(v -> FieldErrorResponse.builder()
                        .field(v.getPropertyPath().toString())
                        .rejectedValue(v.getInvalidValue())
                        .reason(v.getMessage())
                        .build())
                .toList();

        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        ErrorResponse response = new ErrorResponse(errorCode, fieldErrors);

        warnFailure(errorCode, fieldErrors);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParamException (MissingServletRequestParameterException e) {

        FieldErrorResponse fer = FieldErrorResponse.builder()
                .field(e.getParameterName())
                .rejectedValue(null)
                .reason("필수 파라미터가 누락되었습니다.")
                .build();

        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        ErrorResponse response = new ErrorResponse(errorCode, List.of(fer));

        warnFailure(errorCode, List.of(fer));

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatchException (MethodArgumentTypeMismatchException e) {

        Class<?> requiredType = e.getRequiredType();
        String reason = requiredType != null && requiredType.isEnum()
                ? "허용되지 않는 값입니다. 가능한 값: " + Arrays.toString(requiredType.getEnumConstants())
                : "값의 형식이 올바르지 않습니다.";

        FieldErrorResponse fer = FieldErrorResponse.builder()
                .field(e.getName())
                .rejectedValue(null)
                .reason(reason)
                .build();

        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        ErrorResponse response = new ErrorResponse(errorCode, List.of(fer));

        warnFailure(errorCode, List.of(fer));

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException e) {

        String field = "Database";
        Object rejectedValue = null;
        String reason = "데이터 무결성 제약조건 위반입니다.";

        Throwable root = org.springframework.core.NestedExceptionUtils.getMostSpecificCause(e);
        String rootMsg = root.getMessage() != null ? root.getMessage() : "";

        Matcher m1 = Pattern
                .compile("Column '([^']+)' cannot be null")
                .matcher(rootMsg);
        if (m1.find()) {
            field = m1.group(1);
            reason = "null이 될 수 없는 필드입니다.";
        }

        Matcher m2 = Pattern
                .compile("Duplicate entry '([^']*)' for key '([^']+)'")
                .matcher(rootMsg);
        if (m2.find()) {
            rejectedValue = m2.group(1);
            field = m2.group(2);
            reason = "중복된 값입니다.";
        }

        if (rootMsg.contains("foreign key constraint fails")) {
            field = "ForeignKey";
            reason = "참조 무결성 제약조건 위반입니다.";
        }

        FieldErrorResponse fer = FieldErrorResponse.builder()
                .field(field)
                .rejectedValue(rejectedValue)
                .reason(reason)
                .build();

        ErrorCode errorCode = ErrorCode.DATA_INTEGRITY_VIOLATION_REQUEST;
        ErrorResponse response = new ErrorResponse(errorCode, java.util.List.of(fer));

        warnFailure(errorCode, List.of(fer));

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    /**
     * 요청 body 파싱 실패 — Jackson 단계에서 발생.
     * cause 가 InvalidFormatException (enum 값 불일치 / 타입 변환 실패) 이면
     * 어느 필드가 어떤 값으로 거부됐는지, enum 의 경우 허용값 목록까지 응답에 포함.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {

        if (e.getCause() instanceof InvalidFormatException ife) {
            String field = ife.getPath().stream()
                    .map(InvalidFormatException.Reference::getFieldName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));
            if (field.isEmpty()) field = "unknown";

            Class<?> target = ife.getTargetType();
            String reason;
            if (target != null && target.isEnum()) {
                String allowed = Arrays.stream(target.getEnumConstants())
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
                reason = "허용되지 않는 값입니다. 허용값: [" + allowed + "]";
            } else {
                String typeName = target != null ? target.getSimpleName() : "올바른 타입";
                reason = typeName + " 형식이 아닙니다.";
            }

            FieldErrorResponse fer = FieldErrorResponse.builder()
                    .field(field)
                    .rejectedValue(ife.getValue())
                    .reason(reason)
                    .build();

            ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
            warnFailure(errorCode, List.of(fer));

            return ResponseEntity
                    .status(errorCode.getHttpStatus())
                    .body(new ErrorResponse(errorCode, List.of(fer)));
        }

        ErrorCode errorCode = ErrorCode.INVALID_JSON_REQUEST;
        warnFailure(errorCode);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(new ErrorResponse(errorCode));
    }

    /** 그 외 변환 오류 (response 직렬화 실패 등) — fallback */
    @ExceptionHandler(HttpMessageConversionException.class)
    public ResponseEntity<ErrorResponse> handleConversion(HttpMessageConversionException e) {

        ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;
        ErrorResponse response = new ErrorResponse(errorCode);
        recordOnTrace(errorCode, e);

        // 응답 직렬화 실패라 서버 결함이다
        log.error(">>> [Http] 처리 실패 code={} status={} message={}",
                errorCode.getCode(), errorCode.getHttpStatus().value(), errorCode.getMessage(), e);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    /** 멀티파트 업로드 크기 초과 — 서블릿 파싱 단계에서 발생 (컨트롤러 진입 전) */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSize(MaxUploadSizeExceededException e) {

        ErrorCode errorCode = ErrorCode.IMAGE_FILE_TOO_LARGE;
        ErrorResponse response = new ErrorResponse(errorCode);

        warnFailure(errorCode);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    /** 매핑되지 않은 경로 */
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(Exception e) {

        ErrorCode errorCode = ErrorCode.ENDPOINT_NOT_FOUND;
        ErrorResponse response = new ErrorResponse(errorCode);

        warnFailure(errorCode);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    /** 경로는 있지만 메서드가 다른 요청 */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {

        ErrorCode errorCode = ErrorCode.METHOD_NOT_ALLOWED;
        ErrorResponse response = new ErrorResponse(errorCode);

        warnFailure(errorCode);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .allow(e.getSupportedHttpMethods() == null ? new HttpMethod[0] : e.getSupportedHttpMethods().toArray(HttpMethod[]::new))
                .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception e) {

        ErrorCode errorCode = ErrorCode.UNHANDLED_ERROR;
        ErrorResponse response = new ErrorResponse(errorCode);
        recordOnTrace(errorCode, e);

        log.error(">>> [Http] 처리 실패 code={} status={} message={}",
                errorCode.getCode(), errorCode.getHttpStatus().value(), errorCode.getMessage(), e);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    // 처리된 예외는 Spring 이 구간에 안 남겨 직접 기록. 에러 코드는 전부, 에러 표시는 5xx 만
    private void recordOnTrace(ErrorCode errorCode, Throwable ex) {
        Span span = tracer.currentSpan();
        if (span == null) {
            return;
        }
        span.tag(TRACE_ERROR_CODE, errorCode.getCode());
        if (errorCode.getHttpStatus().is5xxServerError()) {
            span.error(ex);
        }
    }

    private void warnFailure(ErrorCode errorCode) {
        log.warn(">>> [Http] 처리 실패 code={} status={} message={}",
                errorCode.getCode(), errorCode.getHttpStatus().value(), errorCode.getMessage());
    }

    // 입력값은 개인정보일 수 있어 필드명만 남긴다
    private void warnFailure(ErrorCode errorCode, List<FieldErrorResponse> fieldErrors) {
        log.warn(">>> [Http] 처리 실패 code={} status={} message={} fields={}",
                errorCode.getCode(),
                errorCode.getHttpStatus().value(),
                errorCode.getMessage(),
                fieldErrors.stream().map(FieldErrorResponse::field).toList());
    }

}
