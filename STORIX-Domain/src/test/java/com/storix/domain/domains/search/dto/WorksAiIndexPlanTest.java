package com.storix.domain.domains.search.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("[AI 검색] 기동 시 AI 색인 맞춤 계획")
class WorksAiIndexPlanTest {

    @Test
    @DisplayName("지금 DB 의 작품은 전부 넣고, 지난번 목록에만 있는 작품은 지운다")
    void upsertAllAndDeleteGone() {
        WorksAiIndexPlan plan = WorksAiIndexPlan.of(List.of(1L, 2L, 3L, 10_000_004L), Set.of(1L, 2L, 4L, 5L));

        assertThat(plan.upsertWorksIds()).containsExactly(1L, 2L, 3L, 10_000_004L);
        assertThat(plan.deleteWorksIds()).containsExactlyInAnyOrder(4L, 5L);
    }

    @Test
    @DisplayName("지난 목록이 없으면 지울 작품도 없다")
    void noDeleteOnFirstRun() {
        WorksAiIndexPlan plan = WorksAiIndexPlan.of(List.of(1L, 2L), Set.of());

        assertThat(plan.upsertWorksIds()).containsExactly(1L, 2L);
        assertThat(plan.deleteWorksIds()).isEmpty();
    }
}
