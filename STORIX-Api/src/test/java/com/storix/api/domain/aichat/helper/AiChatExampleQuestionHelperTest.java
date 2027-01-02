package com.storix.api.domain.aichat.helper;

import com.storix.domain.domains.hashtag.dto.HashtagRecommendResponseDto;
import com.storix.domain.domains.preference.dto.GenreScoreInfo;
import com.storix.domain.domains.works.domain.WorksType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("[AI 채팅] 예시 질문")
class AiChatExampleQuestionHelperTest {

    private static List<HashtagRecommendResponseDto> tags(String... names) {
        return Stream.of(names).map(name -> new HashtagRecommendResponseDto(1L, name, 1L)).toList();
    }

    private static List<GenreScoreInfo> genres(String... names) {
        return Stream.of(names).map(name -> new GenreScoreInfo(name, 10.0)).toList();
    }

    @Test
    @DisplayName("데이터가 없으면 Figma 기본 질문")
    void defaultsWhenNoData() {
        assertThat(AiChatExampleQuestionHelper.build(List.of(), List.of(), List.of(), Set.of(), false))
                .containsExactlyElementsOf(AiChatExampleQuestionHelper.DEFAULT_QUESTIONS);
    }

    @Test
    @DisplayName("장르 하나 · 태그 둘씩 번갈아 놓고, 태그 끝 글자에 맞춰 문장을 만든다")
    void mixGenresAndTags() {
        List<String> questions = AiChatExampleQuestionHelper.build(genres("로판", "무협"), List.of(),
                tags("회귀물", "능력녀", "먼치킨"), Set.of(), false);

        assertThat(questions).startsWith("로판 추천해줘", "회귀물 추천해줘", "능력녀 나오는 작품",
                "무협 추천해줘", "먼치킨 작품 추천");
        assertThat(questions).hasSize(AiChatExampleQuestionHelper.MAX_SIZE).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("점수가 없는 장르는 쓰지 않고, 장르는 최대 3개")
    void onlyScoredGenres() {
        List<GenreScoreInfo> scores = List.of(new GenreScoreInfo("로판", 5.0), new GenreScoreInfo("BL", 4.0),
                new GenreScoreInfo("무협", 3.0), new GenreScoreInfo("판타지", 2.0), new GenreScoreInfo("일상", 0.0));

        assertThat(AiChatExampleQuestionHelper.build(scores, List.of(), List.of(), Set.of(), false))
                .startsWith("로판 추천해줘", "BL 추천해줘", "무협 추천해줘")
                .doesNotContain("판타지 추천해줘", "일상 추천해줘");
    }

    @Test
    @DisplayName("작품 유형을 하나만 골랐으면 장르 질문에 붙인다")
    void worksTypeWord() {
        assertThat(AiChatExampleQuestionHelper.build(genres("로판"), List.of(), List.of(), Set.of(WorksType.WEBNOVEL), false))
                .first().isEqualTo("로판 웹소 추천해줘");
        assertThat(AiChatExampleQuestionHelper.build(genres("로판"), List.of(), List.of(), Set.of(WorksType.WEBTOON), false))
                .first().isEqualTo("로판 웹툰 추천해줘");
        assertThat(AiChatExampleQuestionHelper.build(genres("로판"), List.of(), List.of(),
                Set.of(WorksType.WEBTOON, WorksType.WEBNOVEL), false)).first().isEqualTo("로판 추천해줘");
    }

    @Test
    @DisplayName("칩으로 못 쓰는 태그 · 같은 취향 태그 · 장르와 같은 태그는 뺀다")
    void filterTags() {
        List<String> questions = AiChatExampleQuestionHelper.build(genres("로판"), List.of(),
                tags("왕족/귀족", "친구>연인", "RIDI_ONLY", "단편", "로판", "회귀", "회귀물", "집착공"), Set.of(), false);

        assertThat(questions).startsWith("로판 추천해줘", "회귀 작품 추천", "집착공 나오는 작품");
        assertThat(questions).noneMatch(q -> q.contains("/") || q.contains(">") || q.contains("RIDI")
                || q.startsWith("단편") || q.equals("회귀물 추천해줘"));
    }

    @Test
    @DisplayName("프로필 선호 해시태그를 취향 탐색 추천보다 먼저 쓴다")
    void favoriteTagsFirst() {
        assertThat(AiChatExampleQuestionHelper.build(List.of(), List.of("집착남", "회귀물"), tags("먼치킨", "회귀"),
                Set.of(), false))
                .startsWith("집착남 나오는 작품", "회귀물 추천해줘", "먼치킨 작품 추천")
                .doesNotContain("회귀 작품 추천");
    }

    @Test
    @DisplayName("19금을 안 켰으면 수위 태그를 뺀다")
    void adultTags() {
        List<HashtagRecommendResponseDto> hashtags = tags("고수위", "절륜남", "다정남");

        assertThat(AiChatExampleQuestionHelper.build(List.of(), List.of(), hashtags, Set.of(), false))
                .first().isEqualTo("다정남 나오는 작품");
        assertThat(AiChatExampleQuestionHelper.build(List.of(), List.of(), hashtags, Set.of(), true))
                .startsWith("고수위 작품 추천", "절륜남 나오는 작품", "다정남 나오는 작품");
    }
}
