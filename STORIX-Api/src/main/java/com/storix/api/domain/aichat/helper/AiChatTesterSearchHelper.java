package com.storix.api.domain.aichat.helper;

import com.storix.api.domain.aichat.controller.dto.AiChatTesterSearchRequest;
import com.storix.infrastructure.external.aichat.client.AiServerClient;
import feign.Response;
import feign.RetryableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicLong;

// 평가 스크립트용. AI 서버 SSE 를 가공 없이 넘긴다. 저장 · 사용 횟수 · 지표는 남기지 않는다
@Slf4j
@Component
@Profile({"local", "dev"})
public class AiChatTesterSearchHelper {

    private static final long EMITTER_TIMEOUT_MILLIS = 120_000L;
    private static final int BUFFER_SIZE = 8192;

    private final AiServerClient aiServerClient;
    private final Executor aiChatStreamExecutor;
    private final AtomicLong messageIds = new AtomicLong();

    public AiChatTesterSearchHelper(AiServerClient aiServerClient,
                                    @Qualifier("aiChatStreamExecutor") Executor aiChatStreamExecutor) {
        this.aiServerClient = aiServerClient;
        this.aiChatStreamExecutor = aiChatStreamExecutor;
    }

    public ResponseEntity<?> search(Long userId, AiChatTesterSearchRequest request) {
        Response response;
        try {
            response = aiServerClient.searchStream(request.toAiServerRequest(userId, messageIds.incrementAndGet()));
        } catch (RetryableException e) {
            log.warn(">>> [AiChat] 테스터 검색 AI 서버 연결 실패", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("AI 서버 연결 실패: " + e.getMessage());
        }
        if (response.status() / 100 != 2 || response.body() == null) {
            return passError(response);
        }

        ResponseBodyEmitter emitter = new ResponseBodyEmitter(EMITTER_TIMEOUT_MILLIS);
        try {
            aiChatStreamExecutor.execute(() -> pipe(response, emitter));
        } catch (RejectedExecutionException e) {
            response.close();
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("답변 스트림 실행기 포화");
        }
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .body(emitter);
    }

    // AI 가 거절하면 상태 코드와 본문을 그대로 돌려준다
    private ResponseEntity<byte[]> passError(Response response) {
        try (response) {
            byte[] body = response.body() == null ? new byte[0] : response.body().asInputStream().readAllBytes();
            Collection<String> contentType = response.headers().get(HttpHeaders.CONTENT_TYPE);
            return ResponseEntity.status(response.status())
                    .contentType(contentType == null || contentType.isEmpty()
                            ? MediaType.TEXT_PLAIN
                            : MediaType.parseMediaType(contentType.iterator().next()))
                    .body(body);
        } catch (IOException e) {
            return ResponseEntity.status(response.status())
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(("AI 서버 응답 본문 읽기 실패: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }

    private void pipe(Response response, ResponseBodyEmitter emitter) {
        try (response; InputStream in = response.body().asInputStream()) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = in.read(buffer)) != -1) {
                emitter.send(Arrays.copyOf(buffer, read), MediaType.APPLICATION_OCTET_STREAM);
            }
            emitter.complete();
        } catch (IOException | IllegalStateException e) {
            log.info(">>> [AiChat] 테스터 검색 스트림 중단 {}", e.toString());
            emitter.completeWithError(e);
        }
    }
}
