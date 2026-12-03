package com.storix.api.domain.aichat.helper;

import com.storix.domain.domains.user.domain.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("[AI 채팅] 평가용 debug 칸 대상")
class AiChatDebugHelperTest {

    @ParameterizedTest
    @ValueSource(strings = {"dev", "local"})
    @DisplayName("dev · local 의 테스터만 대상이다")
    void testerOnDevAndLocal(String profile) {
        AiChatDebugHelper helper = new AiChatDebugHelper(profile);

        assertThat(helper.enabledFor(Role.TESTER)).isTrue();
        assertThat(helper.enabledFor(Role.READER)).isFalse();
        assertThat(helper.enabledFor(Role.ADMIN)).isFalse();
    }

    @Test
    @DisplayName("prod 는 테스터여도 대상이 아니다")
    void notOnProd() {
        assertThat(new AiChatDebugHelper("prod").enabledFor(Role.TESTER)).isFalse();
    }
}
