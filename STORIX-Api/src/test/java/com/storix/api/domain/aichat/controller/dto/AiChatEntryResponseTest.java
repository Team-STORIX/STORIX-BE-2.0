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

    private static final List<String> QUESTIONS = List.of("로판 추천해줘");
    private static final AiChatSettingInfo NEVER_SEEN = new AiChatSettingInfo(false, Set.of(), null, null);

    private static AiChatOnboardingStep step(boolean adultVerified, String name) {
        return AiChatEntryResponse.of(NEVER_SEEN, adultVerified, QUESTIONS).onboarding().steps().stream()
                .filter(step -> step.step().equals(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    @DisplayName("온보딩을 안 봤으면 온보딩과 예시 질문을 같이 내려준다")
    void onboardingWhenNeverSeen() {
        AiChatEntryResponse response = AiChatEntryResponse.of(NEVER_SEEN, false, QUESTIONS);

        assertThat(response.onboarding()).isNotNull();
        assertThat(response.onboarding().version()).isEqualTo(AiChatOnboardingHelper.VERSION);
        assertThat(response.exampleQuestions()).isEqualTo(QUESTIONS);
    }

    @Test
    @DisplayName("성인 인증된 사용자는 인증 단계 없이, 서재 작품 단계는 누구에게도 없다")
    void stepsForVerified() {
        assertThat(AiChatEntryResponse.of(NEVER_SEEN, true, QUESTIONS).onboarding().steps())
                .extracting(AiChatOnboardingStep::step)
                .containsExactly("GREETING", "WORKS_TYPE", "WORKS_TYPE_GUIDE", "ADULT", "ADULT_GUIDE", "DONE");
    }

    @Test
    @DisplayName("성인 인증 전이면 19금에서 응을 골랐을 때만 인증 단계를 보여 준다")
    void verificationStepWhenNotVerified() {
        assertThat(AiChatEntryResponse.of(NEVER_SEEN, false, QUESTIONS).onboarding().steps())
                .extracting(AiChatOnboardingStep::step)
                .containsExactly("GREETING", "WORKS_TYPE", "WORKS_TYPE_GUIDE", "ADULT", "ADULT_VERIFICATION",
                        "ADULT_GUIDE", "DONE");

        AiChatOnboardingStep verification = step(false, "ADULT_VERIFICATION");
        assertThat(verification.showIf()).isEqualTo(new AiChatOnboardingCondition("ADULT", "true"));
        assertThat(verification.message()).isNull();
        assertThat(verification.options())
                .extracting(AiChatOnboardingOption::value, AiChatOnboardingOption::label, AiChatOnboardingOption::action)
                .containsExactly(
                        tuple("VERIFY", "성인인증 하러가기", "ADULT_VERIFICATION"),
                        tuple("SKIP", "19금 작품은 제외해줘", null));
        assertThat(step(false, "ADULT").options().get(0).reply()).isEqualTo("19금 작품 추천을 받으려면 성인 인증이 필요하다삐-");
    }

    @Test
    @DisplayName("성인 인증된 사용자는 19금 응에 바로 포함 답이 나온다")
    void adultOnReplyWhenVerified() {
        assertThat(step(true, "ADULT").options().get(0).reply()).isEqualTo("알았다삐- 앞으로 19금 작품도 포함해서 추천하겠다삐-");
    }

    @Test
    @DisplayName("작품 유형은 웹툰 · 웹소설 · 둘 다 좋아요 중 하나이고 고른 값마다 토리 답이 있다")
    void worksTypeOptions() {
        AiChatOnboardingStep worksType = step(false, "WORKS_TYPE");

        assertThat(worksType.options()).extracting(AiChatOnboardingOption::value, AiChatOnboardingOption::label)
                .containsExactly(tuple("WEBTOON", "웹툰"), tuple("WEBNOVEL", "웹소설"), tuple("ANY", "둘 다 좋아요"));
        assertThat(worksType.options()).allSatisfy(option -> assertThat(option.reply()).isNotBlank());
    }

    @Test
    @DisplayName("설정 안내에서 잘 모르겠어를 고르면 다시 설명과 설정 안내 이미지를 보여 준다")
    void guideShowsImageWhenNotSure() {
        assertThat(step(false, "WORKS_TYPE_GUIDE").options())
                .extracting(AiChatOnboardingOption::value, AiChatOnboardingOption::imageKey)
                .containsExactly(tuple("UNDERSTOOD", null), tuple("NOT_SURE", "WORKS_TYPE_SETTING"));
        assertThat(step(false, "ADULT_GUIDE").options())
                .extracting(AiChatOnboardingOption::value, AiChatOnboardingOption::imageKey)
                .containsExactly(tuple("UNDERSTOOD", null), tuple("NOT_SURE", "ADULT_SETTING"));
    }

    @Test
    @DisplayName("지금 버전 온보딩을 봤으면 온보딩 없이 예시 질문만")
    void noOnboardingWhenSeen() {
        AiChatSettingInfo seen = new AiChatSettingInfo(false, Set.of(), AiChatOnboardingHelper.VERSION, null);

        AiChatEntryResponse response = AiChatEntryResponse.of(seen, true, QUESTIONS);

        assertThat(response.onboarding()).isNull();
        assertThat(response.exampleQuestions()).isEqualTo(QUESTIONS);
    }

    @Test
    @DisplayName("지난 버전 온보딩만 봤으면 다시 보여 준다")
    void onboardingAgainWhenOldVersionSeen() {
        AiChatSettingInfo seenOld = new AiChatSettingInfo(false, Set.of(), AiChatOnboardingHelper.VERSION - 1, null);

        assertThat(AiChatEntryResponse.of(seenOld, false, QUESTIONS).onboarding()).isNotNull();
    }
}
