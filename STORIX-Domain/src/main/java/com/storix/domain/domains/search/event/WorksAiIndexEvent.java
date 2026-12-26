package com.storix.domain.domains.search.event;

import java.util.List;

public record WorksAiIndexEvent(List<Long> upsertWorksIds, List<Long> deleteWorksIds) {
}
