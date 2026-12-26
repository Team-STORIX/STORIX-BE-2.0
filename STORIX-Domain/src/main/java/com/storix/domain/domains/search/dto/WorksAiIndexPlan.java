package com.storix.domain.domains.search.dto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record WorksAiIndexPlan(List<Long> upsertWorksIds, List<Long> deleteWorksIds) {

    public static WorksAiIndexPlan of(List<Long> currentWorksIds, Set<Long> previousWorksIds) {
        Set<Long> gone = new HashSet<>(previousWorksIds);
        gone.removeAll(new HashSet<>(currentWorksIds));
        return new WorksAiIndexPlan(currentWorksIds, List.copyOf(gone));
    }
}
