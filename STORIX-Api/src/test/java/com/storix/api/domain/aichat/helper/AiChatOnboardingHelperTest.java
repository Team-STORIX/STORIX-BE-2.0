package com.storix.api.domain.aichat.helper;

import com.storix.domain.domains.aichat.dto.AiChatOnboardingLine;
import com.storix.domain.domains.aichat.exception.AiChatInvalidOnboardingVersionException;
import com.storix.domain.domains.works.domain.WorksType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.storix.domain.domains.aichat.domain.AiChatMessageRole.CHATBOT;
import static com.storix.domain.domains.aichat.domain.AiChatMessageRole.USER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("[AI 채팅] 온보딩 기록")
class AiChatOnboardingHelperTest {

    @Test
    @DisplayName("작품 유형 · 19금은 고른 답과 토리 답이 남고, 토리 답 뒤 안내 문구는 같은 말풍선에 이어 붙는다")
    void transcript() {
        List<AiChatOnboardingLine> lines = AiChatOnboardingHelper.transcript(true, List.of(WorksType.WEBTOON));

        assertThat(lines).extracting(AiChatOnboardingLine::role)
                .containsExactly(CHATBOT, CHATBOT, USER, CHATBOT, CHATBOT, USER, CHATBOT, CHATBOT);
        assertThat(lines.get(2).content()).isEqualTo("웹툰");
        assertThat(lines.get(3).content()).isEqualTo(
                "좋다삐- 앞으로 웹툰 위주로 추천하겠다삐-\n위의 설정 톱니바퀴에서 추천 작품 유형을 언제든지 바꿀 수 있다삐!");
        assertThat(lines.get(4).content()).isEqualTo("다음으로, 19금 작품 추천을 원하나삐?");
        assertThat(lines.get(5).content()).isEqualTo("응, 추천해줘");
        assertThat(lines.get(6).content()).isEqualTo(
                "알았다삐- 앞으로 19금 작품도 포함해서 추천하겠다삐-\n위의 설정 > 19금 작품 추천에서 언제든지 설정을 바꿀 수 있다삐!");
        assertThat(lines.get(7).content()).isEqualTo("앞으로 잘 부탁한다삐- 찾고 싶은 작품이 있다면 언제든 물어봐도 좋다삐-");
    }

    @Test
    @DisplayName("유형을 비우면 둘 다 좋아요, 19금을 끄면 제외 답이 남는다")
    void transcriptForAnyAndAdultOff() {
        List<AiChatOnboardingLine> lines = AiChatOnboardingHelper.transcript(false, List.of());

        assertThat(lines.get(2)).isEqualTo(new AiChatOnboardingLine(USER, "둘 다 좋아요"));
        assertThat(lines.get(3).content()).startsWith("웹툰과 웹소설 모두 다양하게 추천하겠다삐-\n");
        assertThat(lines.get(5)).isEqualTo(new AiChatOnboardingLine(USER, "아니, 추천받지 않을래"));
        assertThat(lines.get(6).content()).startsWith("알았다삐- 앞으로 19금 작품은 제외하고 추천하겠다삐-\n");
    }

    @Test
    @DisplayName("웹툰 · 웹소설을 둘 다 보내도 둘 다 좋아요로 남는다")
    void transcriptForBothTypes() {
        List<AiChatOnboardingLine> lines = AiChatOnboardingHelper.transcript(false,
                List.of(WorksType.WEBTOON, WorksType.WEBNOVEL));

        assertThat(lines.get(2).content()).isEqualTo("둘 다 좋아요");
    }

    @Test
    @DisplayName("기록에는 인증 안내 단계가 남지 않는다")
    void transcriptHasNoVerificationStep() {
        assertThat(AiChatOnboardingHelper.transcript(true, List.of()))
                .extracting(AiChatOnboardingLine::content)
                .doesNotContain("19금 작품 추천을 받으려면 성인 인증이 필요하다삐-", "성인인증 하러가기");
    }

    @Test
    @DisplayName("지금 버전이 아니면 거절한다")
    void rejectOldVersion() {
        assertThatThrownBy(() -> AiChatOnboardingHelper.requireCurrentVersion(AiChatOnboardingHelper.VERSION - 1))
                .isSameAs(AiChatInvalidOnboardingVersionException.EXCEPTION);
    }
}
