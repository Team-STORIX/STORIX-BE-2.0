package com.storix.domain.domains.works.dto;

import com.storix.domain.domains.hashtag.domain.Hashtag;
import com.storix.domain.domains.works.domain.AgeClassification;
import com.storix.domain.domains.works.domain.Genre;
import com.storix.domain.domains.works.domain.Platform;
import com.storix.domain.domains.works.domain.Works;
import com.storix.domain.domains.works.domain.WorksType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("[작품] AI 검색 색인 문서")
class WorksAiDocumentTest {

    private static Works works(AgeClassification age) {
        Works works = Works.builder()
                .worksName("전지적 독자 시점")
                .artistName("싱숑, 슬리피-C")
                .author("싱숑")
                .illustrator("표지작가")
                .originalAuthor("싱숑")
                .ageClassification(age)
                .description("소설 속 세계")
                .genre(Genre.FANTASY)
                .thumbnailUrl("cover.png")
                .worksType(WorksType.WEBTOON)
                .build();
        ReflectionTestUtils.setField(works, "id", 7L);
        works.addPlatform(Platform.NAVER_WEBTOON);
        works.addHashtags(Set.of(new Hashtag("회귀"), new Hashtag("멸망")));
        return works;
    }

    @Test
    @DisplayName("enum 은 이름으로, 작가는 쪼개 중복을 빼고 표지 일러스트는 넣지 않는다")
    void convert() {
        WorksAiDocument document = WorksAiDocument.of(works(AgeClassification.ALL), List.of("전독시"));

        assertThat(document.workId()).isEqualTo(7L);
        assertThat(document.title()).isEqualTo("전지적 독자 시점");
        assertThat(document.nicknames()).containsExactly("전독시");
        assertThat(document.authors()).containsExactly("싱숑", "슬리피-C");
        assertThat(document.description()).isEqualTo("소설 속 세계");
        assertThat(document.tags()).containsExactly("멸망", "회귀");
        assertThat(document.genres()).containsExactly("FANTASY");
        assertThat(document.workType()).isEqualTo("WEBTOON");
        assertThat(document.platforms()).containsExactly("NAVER_WEBTOON");
        assertThat(document.adult()).isFalse();
    }

    @Test
    @DisplayName("19금 연령가면 adult")
    void adult() {
        assertThat(WorksAiDocument.of(works(AgeClassification.AGE_18), List.of()).adult()).isTrue();
    }
}
