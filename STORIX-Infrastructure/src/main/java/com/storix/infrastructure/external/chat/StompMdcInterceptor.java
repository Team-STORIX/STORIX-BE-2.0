package com.storix.infrastructure.external.chat;

import com.storix.common.utils.STORIXStatic;
import com.storix.domain.domains.user.adaptor.AuthUserDetails;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.simp.annotation.support.SimpAnnotationMethodMessageHandler;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ExecutorChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Locale;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StompMdcInterceptor implements ExecutorChannelInterceptor {

    private static final String OBSERVATION_NAME = "stomp.message";

    // beforeHandle · afterMessageHandled 는 같은 스레드
    private static final ThreadLocal<Observation.Scope> SCOPE = new ThreadLocal<>();

    private final ObservationRegistry observationRegistry;

    @Override
    public Message<?> beforeHandle(Message<?> message, MessageChannel channel, MessageHandler handler) {
        if (!(handler instanceof SimpAnnotationMethodMessageHandler)) return message;

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) return message;

        String destination = accessor.getDestination();

        // STOMP 메시지 구간 직접 생성. traceId 는 이 구간 것, 트레이싱이 꺼져 있으면 직접 생성
        // 구간 이름은 소문자. 대문자는 Micrometer 가 s-t-o-m-p 처럼 쪼갬
        Observation observation = Observation.createNotStarted(OBSERVATION_NAME, observationRegistry)
                .contextualName("stomp " + String.valueOf(accessor.getCommand()).toLowerCase(Locale.ROOT))
                .lowCardinalityKeyValue("stomp.command", String.valueOf(accessor.getCommand()))
                .highCardinalityKeyValue("stomp.destination", String.valueOf(destination))
                .start();
        SCOPE.set(observation.openScope());
        if (MDC.get(STORIXStatic.Mdc.TRACE_ID) == null) {
            MDC.put(STORIXStatic.Mdc.TRACE_ID, UUID.randomUUID().toString().replace("-", ""));
        }

        if (destination != null) MDC.put(STORIXStatic.Mdc.ENDPOINT, destination);

        Principal user = accessor.getUser();
        if (user instanceof Authentication auth && auth.getPrincipal() instanceof AuthUserDetails details) {
            MDC.put(STORIXStatic.Mdc.USER_ID, String.valueOf(details.getUserId()));
            MDC.put(STORIXStatic.Mdc.ROLE, details.getRole().getStringValue());
        }
        return message;
    }

    @Override
    public void afterMessageHandled(
            Message<?> message, MessageChannel channel, MessageHandler handler, Exception ex
    ) {
        if (!(handler instanceof SimpAnnotationMethodMessageHandler)) return;

        Observation.Scope scope = SCOPE.get();
        SCOPE.remove();
        if (scope != null) {
            Observation observation = scope.getCurrentObservation();
            scope.close();
            if (ex != null) {
                observation.error(ex);
            }
            observation.stop();
        }

        MDC.remove(STORIXStatic.Mdc.TRACE_ID);
        MDC.remove(STORIXStatic.Mdc.ENDPOINT);
        MDC.remove(STORIXStatic.Mdc.USER_ID);
        MDC.remove(STORIXStatic.Mdc.ROLE);
    }
}
