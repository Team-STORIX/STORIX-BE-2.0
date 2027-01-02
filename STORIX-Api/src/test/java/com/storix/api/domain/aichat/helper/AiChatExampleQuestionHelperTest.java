package com.storix.api.domain.aichat.helper;

import com.storix.domain.domains.preference.dto.GenreScoreInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("[AI 채팅] 예시 질문")
class AiChatExampleQuestionHelperTest {

    private static final List<GenreScoreInfo> ROFAN_FIRST = List.of(
            new GenreScoreInfo("로판", 10.0), new GenreScoreInfo("BL", 5.0), new GenreScoreInfo("무협", 0.0));

    private static List<String> withCommon(String... personal) {
        List<String> expected = new ArrayList<>(List.of(personal));
        expected.addAll(AiChatExampleQuestionHelper.COMMON_QUESTIONS);
        return expected;
    }

    @Test
    @DisplayName("최애 장르 → 선호 해시태그 1위 → 공통 8개 순서")
    void personalThenCommon() {
        assertThat(AiChatExampleQuestionHelper.build(ROFAN_FIRST, List.of("집착남", "다정남"), false))
                .containsExactlyElementsOf(withCommon("로판 추천해줘", "집착남 작품 알려줘"));
    }

    @Test
    @DisplayName("개인 데이터가 없으면 공통 8개만")
    void commonOnlyWithoutData() {
        List<GenreScoreInfo> noScore = List.of(new GenreScoreInfo("로판", 0.0));

        assertThat(AiChatExampleQuestionHelper.build(noScore, List.of(), false))
                .containsExactlyElementsOf(AiChatExampleQuestionHelper.COMMON_QUESTIONS);
    }

    @Test
    @DisplayName("선호 해시태그가 없으면 장르 다음에 바로 공통")
    void genreOnly() {
        assertThat(AiChatExampleQuestionHelper.build(ROFAN_FIRST, List.of(), false))
                .containsExactlyElementsOf(withCommon("로판 추천해줘"));
    }

    @Test
    @DisplayName("칩으로 못 쓰는 태그 · 19금을 안 켰을 때 수위 태그는 건너뛰고 다음 순위를 쓴다")
    void skipUnusableTags() {
        assertThat(AiChatExampleQuestionHelper.build(List.of(), List.of("왕족/귀족", "고수위", "계약결혼"), false))
                .first().isEqualTo("계약결혼 작품 알려줘");
        assertThat(AiChatExampleQuestionHelper.build(List.of(), List.of("고수위", "계약결혼"), true))
                .first().isEqualTo("고수위 작품 알려줘");
    }

    @Test
    @DisplayName("선호 해시태그와 같은 취향의 공통 질문은 뺀다")
    void dropSameTasteCommon() {
        List<String> questions = AiChatExampleQuestionHelper.build(List.of(), List.of("회귀"), false);

        assertThat(questions).first().isEqualTo("회귀 작품 알려줘");
        assertThat(questions).doesNotContain("회귀물 추천 좀").hasSize(8);
    }
}
