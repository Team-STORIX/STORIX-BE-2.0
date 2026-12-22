package com.storix.domain.domains.works.dto;

import com.storix.domain.domains.works.domain.AdultContentPolicy;

// 기록 화면 상단 작품 정보. 성인 인증이 유효하지 않으면 표지를 가린다
public record WorksHeaderInfo(
        Long worksId,
        String worksName,
        String artistName,
        String thumbnailUrl,
        String worksType,
        boolean isAdultOnly,
        boolean isBlinded
) {
    public static WorksHeaderInfo of(LibraryWorksInfo works, boolean excludeAdult) {
        boolean isAdultOnly = AdultContentPolicy.isAdultOnly(works.ageClassification());
        boolean isBlinded = isAdultOnly && excludeAdult;

        return new WorksHeaderInfo(
                works.worksId(),
                works.worksName(),
                works.artistName(),
                isBlinded ? null : works.thumbnailUrl(),
                works.worksType() != null ? works.worksType().getDbValue() : null,
                isAdultOnly,
                isBlinded
        );
    }
}
