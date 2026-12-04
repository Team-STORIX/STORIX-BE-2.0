package com.storix.api.domain.aichat.controller;

import com.storix.api.domain.aichat.helper.AiChatTesterSearchHelper;
import com.storix.api.domain.aichat.usecase.AiChatTestUseCase;
import com.storix.domain.domains.aichat.service.AiChatResetService;
import com.storix.infrastructure.external.aichat.client.AiServerClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@DisplayName("[AI 채팅] 테스터 API 는 dev · local 에만 등록")
class AiChatTestControllerProfileTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(AiChatResetService.class, () -> mock(AiChatResetService.class))
            .withBean(AiServerClient.class, () -> mock(AiServerClient.class))
            .withBean("aiChatStreamExecutor", Executor.class, () -> Runnable::run)
            .withUserConfiguration(AiChatTestController.class, AiChatTestUseCase.class, AiChatTesterSearchHelper.class);

    @Test
    @DisplayName("prod 에는 테스터 검색 스트림이 등록되지 않는다")
    void notInProd() {
        runner.withInitializer(context -> context.getEnvironment().setActiveProfiles("prod"))
                .run(context -> {
                    assertThat(context).doesNotHaveBean(AiChatTestController.class);
                    assertThat(context).doesNotHaveBean(AiChatTestUseCase.class);
                    assertThat(context).doesNotHaveBean(AiChatTesterSearchHelper.class);
                });
    }

    @ParameterizedTest
    @ValueSource(strings = {"dev", "local"})
    @DisplayName("dev · local 에는 등록된다")
    void inDevAndLocal(String profile) {
        runner.withInitializer(context -> context.getEnvironment().setActiveProfiles(profile))
                .run(context -> {
                    assertThat(context).hasSingleBean(AiChatTestController.class);
                    assertThat(context).hasSingleBean(AiChatTesterSearchHelper.class);
                });
    }
}
