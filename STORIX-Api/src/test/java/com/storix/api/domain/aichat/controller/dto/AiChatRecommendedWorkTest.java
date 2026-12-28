package com.storix.api.domain.aichat.controller.dto;

import com.storix.domain.domains.works.domain.Genre;
import com.storix.domain.domains.works.domain.Platform;
import com.storix.domain.domains.works.domain.WorksType;
import com.storix.domain.domains.works.dto.WorksCardInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("[AI 채팅] 추천 카드")
class AiChatRecommendedWorkTest {

    private static final AiChatRawWork RAW = new AiChatRawWork(1, 5L, "이유",
            List.of(new AiChatMatchedClue("은발 보라 눈", "COVER"), new AiChatMatchedClue("로판", "GENRE")));

    private static WorksCardInfo card(boolean adult) {
        return new WorksCardInfo(5L, "작품", "작가", "cover.png", WorksType.WEBTOON, Genre.ROFAN, List.of(Platform.KAKAO_PAGE), adult);
    }

    @Test
    @DisplayName("성인 인증 전이면 19금 작품 표지와 표지 단서를 가린다")
    void blindAdultCoverWhenNotVerified() {
        AiChatRecommendedWork work = AiChatRecommendedWork.of(RAW, card(true), false, true);

        assertThat(work.isAdultOnly()).isTrue();
        assertThat(work.isBlinded()).isTrue();
        assertThat(work.thumbnailUrl()).isNull();
        assertThat(work.title()).isEqualTo("작품");
        assertThat(work.artistName()).isEqualTo("작가");
        assertThat(work.matchedClues()).extracting(AiChatMatchedClue::source).containsExactly("GENRE");
    }

    @Test
    @DisplayName("성인 인증이면 19금 작품도 표지를 그대로 보여 준다")
    void showAdultCoverWhenVerified() {
        AiChatRecommendedWork work = AiChatRecommendedWork.of(RAW, card(true), true, true);

        assertThat(work.isBlinded()).isFalse();
        assertThat(work.thumbnailUrl()).isEqualTo("cover.png");
        assertThat(work.matchedClues()).hasSize(2);
    }

    @Test
    @DisplayName("19금이 아닌 작품은 인증과 상관없이 그대로 보여 준다")
    void showNonAdultCover() {
        AiChatRecommendedWork work = AiChatRecommendedWork.of(RAW, card(false), false, true);

        assertThat(work.isAdultOnly()).isFalse();
        assertThat(work.isBlinded()).isFalse();
        assertThat(work.thumbnailUrl()).isEqualTo("cover.png");
    }

    @Test
    @DisplayName("플랫폼이 여러 개면 전부 내려 주고 platform 은 그중 첫 번째")
    void exposeAllPlatforms() {
        WorksCardInfo card = new WorksCardInfo(5L, "작품", "작가", "cover.png", WorksType.WEBTOON, Genre.ROFAN,
                List.of(Platform.NAVER_WEBTOON, Platform.KAKAO_PAGE, Platform.RIDIBOOKS), false);

        AiChatRecommendedWork work = AiChatRecommendedWork.of(RAW, card, false, true);

        assertThat(work.platforms()).containsExactly("네이버 웹툰", "카카오페이지", "리디북스");
        assertThat(work.platform()).isEqualTo("네이버 웹툰");
    }

    @Test
    @DisplayName("플랫폼이 없으면 빈 목록, platform 은 null")
    void noPlatform() {
        WorksCardInfo card = new WorksCardInfo(5L, "작품", "작가", "cover.png", WorksType.WEBTOON, Genre.ROFAN,
                List.of(), false);

        AiChatRecommendedWork work = AiChatRecommendedWork.of(RAW, card, false, true);

        assertThat(work.platforms()).isEmpty();
        assertThat(work.platform()).isNull();
    }

    @Test
    @DisplayName("테스터가 아니면 작품 찾은 단서를 주지 않는다")
    void hideCluesForNonTester() {
        AiChatRecommendedWork work = AiChatRecommendedWork.of(RAW, card(false), false, false);

        assertThat(work.matchedClues()).isEmpty();
        assertThat(work.title()).isEqualTo("작품");
    }

    @Test
    @DisplayName("작품 유형을 이름으로 내려 준다")
    void exposeWorksType() {
        AiChatRecommendedWork work = AiChatRecommendedWork.of(RAW, card(false), false, true);

        assertThat(work.worksType()).isEqualTo("웹툰");
    }
}
