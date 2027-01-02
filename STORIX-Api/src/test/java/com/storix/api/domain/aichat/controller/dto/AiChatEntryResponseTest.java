package com.storix.api.domain.aichat.controller.dto;

import com.storix.api.domain.aichat.helper.AiChatOnboardingHelper;
import com.storix.domain.domains.aichat.dto.AiChatSettingInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@DisplayName("[AI 채팅] 진입 응답")
class AiChatEntryResponseTest {

    private static final AiChatSettingInfo NEVER_SEEN = new AiChatSettingInfo(false, Set.of(), null, null);

    private static AiChatOnboardingStep step(boolean adultVerified, String name) {
        return AiChatEntryResponse.of(NEVER_SEEN, adultVerified).onboarding().steps().stream()
                .filter(step -> step.step().equals(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    @DisplayName("온보딩을 안 봤으면 온보딩과 예시 질문을 같이 내려준다")
    void onboardingWhenNeverSeen() {
        AiChatEntryResponse response = AiChatEntryResponse.of(NEVER_SEEN, false);

        assertThat(response.onboarding()).isNotNull();
        assertThat(response.onboarding().version()).isEqualTo(AiChatOnboardingHelper.VERSION);
        assertThat(response.exampleQuestions()).isNotEmpty();
    }

    @Test
    @DisplayName("성인 인증과 상관없이 같은 단계를 보여 준다. 서재 작품 단계는 없다")
    void sameStepsForEveryone() {
        List<String> expected = List.of("GREETING", "WORKS_TYPE", "WORKS_TYPE_GUIDE", "ADULT", "ADULT_GUIDE", "DONE");

        assertThat(AiChatEntryResponse.of(NEVER_SEEN, false).onboarding().steps())
                .extracting(AiChatOnboardingStep::step).containsExactlyElementsOf(expected);
        assertThat(AiChatEntryResponse.of(NEVER_SEEN, true).onboarding().steps())
                .extracting(AiChatOnboardingStep::step).containsExactlyElementsOf(expected);
    }

    @Test
    @DisplayName("작품 유형은 웹툰 · 웹소설 · 둘 다 좋아요 중 하나이고 고른 값마다 토리 답이 있다")
    void worksTypeOptions() {
        AiChatOnboardingStep worksType = step(false, "WORKS_TYPE");

        assertThat(worksType.options()).extracting(AiChatOnboardingOption::value)
                .containsExactly("WEBTOON", "WEBNOVEL", "ANY");
        assertThat(worksType.options()).extracting(AiChatOnboardingOption::label)
                .containsExactly("웹툰", "웹소설", "둘 다 좋아요");
        assertThat(worksType.options()).allSatisfy(option -> assertThat(option.reply()).isNotBlank());
    }

    @Test
    @DisplayName("설정 안내에서 잘 모르겠어를 고르면 다시 설명과 설정 안내 이미지를 보여 준다")
    void guideShowsImageWhenNotSure() {
        assertThat(step(false, "WORKS_TYPE_GUIDE").options())
                .extracting(AiChatOnboardingOption::value, AiChatOnboardingOption::imageKey)
                .containsExactly(
                        tuple("UNDERSTOOD", null),
                        tuple("NOT_SURE", "WORKS_TYPE_SETTING"));
        assertThat(step(false, "ADULT_GUIDE").options().get(1).imageKey()).isEqualTo("ADULT_SETTING");
    }

    @Test
    @DisplayName("성인 인증 전이면 19금 켜기에 인증 안내 문구가 붙는다")
    void adultNeedsVerificationWhenNotVerified() {
        AiChatOnboardingOption on = step(false, "ADULT").options().get(0);

        assertThat(on.value()).isEqualTo("true");
        assertThat(on.verificationReply()).isEqualTo("19금 작품 추천을 받으려면 성인 인증이 필요하다삐-");
        assertThat(on.reply()).isEqualTo("알았다삐- 앞으로 19금 작품도 포함해서 추천하겠다삐-");
    }

    @Test
    @DisplayName("성인 인증된 사용자는 19금 켜기에 인증 안내가 없다")
    void adultWithoutVerificationWhenVerified() {
        assertThat(step(true, "ADULT").options())
                .allSatisfy(option -> assertThat(option.verificationReply()).isNull());
    }

    @Test
    @DisplayName("지금 버전 온보딩을 봤으면 온보딩 없이 예시 질문만")
    void noOnboardingWhenSeen() {
        AiChatSettingInfo seen = new AiChatSettingInfo(false, Set.of(), AiChatOnboardingHelper.VERSION, null);

        AiChatEntryResponse response = AiChatEntryResponse.of(seen, true);

        assertThat(response.onboarding()).isNull();
        assertThat(response.exampleQuestions()).isNotEmpty();
    }

    @Test
    @DisplayName("지난 버전 온보딩만 봤으면 다시 보여 준다")
    void onboardingAgainWhenOldVersionSeen() {
        AiChatSettingInfo seenOld = new AiChatSettingInfo(false, Set.of(), AiChatOnboardingHelper.VERSION - 1, null);

        assertThat(AiChatEntryResponse.of(seenOld, false).onboarding()).isNotNull();
    }
}
