package com.storix.infrastructure.global.security;

import com.storix.common.utils.STORIXStatic;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class MdcContextFilter extends OncePerRequestFilter {

    private static final Pattern TRACE_ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{1,64}");

    private final Tracer tracer;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain
    ) throws ServletException, IOException {
        // traceId 는 트레이싱이 켜져 있으면 Micrometer 몫, 꺼져 있으면(NOOP 구간, 빈 traceId) 직접 생성
        Span span = tracer.currentSpan();
        String spanTraceId = span == null ? null : span.context().traceId();
        boolean ownTraceId = spanTraceId == null || spanTraceId.isBlank();
        String traceId = ownTraceId
                ? resolveTraceId(request.getHeader(STORIXStatic.Mdc.TRACE_ID_HEADER))
                : spanTraceId;
        if (ownTraceId) {
            MDC.put(STORIXStatic.Mdc.TRACE_ID, traceId);
        }
        response.setHeader(STORIXStatic.Mdc.TRACE_ID_HEADER, traceId);

        String uri = request.getRequestURI();

        MDC.put(STORIXStatic.Mdc.ENDPOINT, uri);
        MDC.put(STORIXStatic.Mdc.HTTP_METHOD, request.getMethod());

        boolean logged = isLogged(uri);
        long startedAt = System.nanoTime();

        if (logged) {
            String query = request.getQueryString();
            if (query == null) {
                log.info(">>> [Http] 요청 진입");
            } else {
                log.info(">>> [Http] 요청 진입 query={}", query);
            }
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            if (logged) {
                log.info(">>> [Http] 요청 완료 status={} tookMs={}",
                        response.getStatus(),
                        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
            }
            if (ownTraceId) {
                MDC.remove(STORIXStatic.Mdc.TRACE_ID);
            }
            MDC.remove(STORIXStatic.Mdc.ENDPOINT);
            MDC.remove(STORIXStatic.Mdc.HTTP_METHOD);
            MDC.remove(STORIXStatic.Mdc.USER_ID);
            MDC.remove(STORIXStatic.Mdc.ROLE);
        }
    }

    private boolean isLogged(String uri) {
        return STORIXStatic.UNTRACED_URI_PREFIXES.stream().noneMatch(uri::startsWith);
    }

    private String resolveTraceId(String fromHeader) {
        if (fromHeader != null && TRACE_ID_PATTERN.matcher(fromHeader).matches()) {
            return fromHeader;
        }
        return UUID.randomUUID().toString().replace("-", "");
    }
}
