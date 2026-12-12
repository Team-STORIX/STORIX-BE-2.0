package com.storix.infrastructure.config;

import com.storix.common.utils.STORIXStatic;
import io.micrometer.observation.ObservationPredicate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.observation.ServerRequestObservationContext;

@Configuration
public class TracingConfig {

    // Alloy 가 15초마다 긁는 /actuator 등은 트레이스 · 요청 지표 제외
    @Bean
    public ObservationPredicate untracedPathPredicate() {
        return (name, context) -> !(context instanceof ServerRequestObservationContext server
                && STORIXStatic.UNTRACED_URI_PREFIXES.stream().anyMatch(server.getCarrier().getRequestURI()::startsWith));
    }
}
