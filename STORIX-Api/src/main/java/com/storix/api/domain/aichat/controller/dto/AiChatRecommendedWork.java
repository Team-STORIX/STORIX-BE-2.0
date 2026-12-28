package com.storix.api.domain.aichat.controller.dto;

import com.storix.domain.domains.works.domain.Platform;
import com.storix.domain.domains.works.dto.WorksCardInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record AiChatRecommendedWork(

        @Schema(description = "추천 순위. 1부터")
        int rank,

        Long workId,

        String title,

        @Schema(description = "작가명. 일반 작품 카드와 같은 값", example = "작가")
        String artistName,

        @Schema(description = "성인 인증 전이면 19금 작품은 null", nullable = true)
        String thumbnailUrl,

        @Schema(description = "platforms 의 첫 번째. 카드에는 platforms 를 쓴다. FE 가 옮기면 지움", example = "카카오페이지", nullable = true, deprecated = true)
        String platform,

        @Schema(description = "작품이 있는 플랫폼 전체. 카드에 모두 그린다. 작품 상세와 같은 순서, 없으면 빈 목록", example = "[\"네이버 웹툰\", \"카카오페이지\"]")
        List<String> platforms,

        @Schema(description = "작품 유형. 웹툰 · 웹소설 · 만화 · 단행본. 카드에 그린다", example = "웹툰")
        String worksType,

        @Schema(example = "로판", nullable = true)
        String genre,

        @Schema(description = "19금 작품")
        boolean isAdultOnly,

        @Schema(description = "성인 인증 전이라 표지를 가림. 일반 검색 카드와 같게 그린다")
        boolean isBlinded,

        @Schema(description = "추천 이유. 본문에 작품별 이유가 들어가 카드에는 안 그린다. 호환용으로 남김", deprecated = true)
        String reason,

        @Schema(description = "작품을 찾은 단서. 분석용이라 테스터 계정에만 주고 그 밖에는 빈 목록. 비어 있으면 단서 영역을 그리지 않는다. 표지를 가리면 표지 단서(COVER)도 뺀다")
        List<AiChatMatchedClue> matchedClues
) {
    public static final String COVER_SOURCE = "COVER";

    public static AiChatRecommendedWork of(AiChatRawWork raw, WorksCardInfo card, boolean adultVerified,
                                           boolean showClues) {
        boolean blinded = card.adult() && !adultVerified;
        List<AiChatMatchedClue> clues = !showClues ? List.of()
                : blinded ? raw.matchedClues().stream().filter(clue -> !COVER_SOURCE.equals(clue.source())).toList()
                : raw.matchedClues();
        List<String> platforms = card.platforms().stream().map(Platform::getDbValue).toList();
        return new AiChatRecommendedWork(raw.rank(), raw.workId(), card.worksName(), card.artistName(),
                blinded ? null : card.thumbnailUrl(),
                platforms.isEmpty() ? null : platforms.get(0), platforms,
                card.worksType() == null ? null : card.worksType().getDbValue(),
                card.genre() == null ? null : card.genre().getDbValue(),
                card.adult(), blinded, raw.reason(), clues);
    }
}
