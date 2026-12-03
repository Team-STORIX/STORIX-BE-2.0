package com.storix.api.domain.adultverification.controller;

import com.storix.api.domain.adultverification.usecase.AdultVerificationTestUseCase;
import com.storix.domain.domains.adultverification.service.AdultVerificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@DisplayName("[성인인증] 테스터 API 는 dev · local 에만 등록")
class AdultVerificationTestControllerProfileTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(AdultVerificationService.class, () -> mock(AdultVerificationService.class))
            .withUserConfiguration(AdultVerificationTestController.class, AdultVerificationTestUseCase.class);

    @Test
    @DisplayName("prod 에는 컨트롤러 · UseCase 가 없다")
    void notRegisteredInProd() {
        runner.withInitializer(context -> context.getEnvironment().setActiveProfiles("prod"))
                .run(context -> {
                    assertThat(context).doesNotHaveBean(AdultVerificationTestController.class);
                    assertThat(context).doesNotHaveBean(AdultVerificationTestUseCase.class);
                });
    }

    @ParameterizedTest
    @ValueSource(strings = {"dev", "local"})
    @DisplayName("dev · local 에는 등록된다")
    void registeredInDevAndLocal(String profile) {
        runner.withInitializer(context -> context.getEnvironment().setActiveProfiles(profile))
                .run(context -> {
                    assertThat(context).hasSingleBean(AdultVerificationTestController.class);
                    assertThat(context).hasSingleBean(AdultVerificationTestUseCase.class);
                });
    }
}
