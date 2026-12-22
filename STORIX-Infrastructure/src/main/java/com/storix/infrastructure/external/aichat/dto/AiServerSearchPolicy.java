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
        Long preferredWorkId
) {
}
