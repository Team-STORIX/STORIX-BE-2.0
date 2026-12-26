package com.storix.infrastructure.external.aichat.config;

import com.storix.common.utils.STORIXStatic;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("[AI 검색] AI 서버 호출 traceId 헤더")
class AiServerClientConfigTest {

    private final RequestInterceptor interceptor = new AiServerClientConfig().aiServerTraceIdInterceptor();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    @DisplayName("MDC traceId 를 X-Trace-Id 헤더로 넘긴다")
    void forwardsTraceId() {
        MDC.put(STORIXStatic.Mdc.TRACE_ID, "abc123");
        RequestTemplate template = new RequestTemplate();

        interceptor.apply(template);

        assertThat(template.headers().get(STORIXStatic.Mdc.TRACE_ID_HEADER)).containsExactly("abc123");
    }

    @Test
    @DisplayName("MDC traceId 가 없으면 헤더를 붙이지 않는다")
    void skipsWithoutTraceId() {
        RequestTemplate template = new RequestTemplate();

        interceptor.apply(template);

        assertThat(template.headers()).doesNotContainKey(STORIXStatic.Mdc.TRACE_ID_HEADER);
    }

    @Test
    @DisplayName("128자를 넘는 traceId 는 넘기지 않는다")
    void skipsTooLongTraceId() {
        MDC.put(STORIXStatic.Mdc.TRACE_ID, "a".repeat(129));
        RequestTemplate template = new RequestTemplate();

        interceptor.apply(template);

        assertThat(template.headers()).doesNotContainKey(STORIXStatic.Mdc.TRACE_ID_HEADER);
    }
}
