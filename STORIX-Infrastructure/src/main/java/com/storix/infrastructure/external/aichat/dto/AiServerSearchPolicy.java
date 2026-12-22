package com.storix.infrastructure.external.aichat.dto;

import com.storix.domain.domains.works.domain.WorksType;

import java.util.List;
import java.util.Set;

public record AiServerSearchPolicy(
        boolean adultDefault,
        boolean adultVerified,
        Set<WorksType> workTypes,
        List<Long> excludedWorkIds,
        // 온보딩에서 고른 서재 작품. 질문에 단서가 부족할 때만 AI 가 비슷한 작품을 찾는다
        Long preferredWorkId,
        // 최근에 담은 순, 최대 MAX_FAVORITE_WORKS 개. 없으면 빈 배열
        List<Long> favoriteWorkIds
) {
    public static final int MAX_FAVORITE_WORKS = 20;
}
