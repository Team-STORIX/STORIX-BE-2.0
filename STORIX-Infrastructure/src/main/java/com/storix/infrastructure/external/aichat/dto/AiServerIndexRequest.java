package com.storix.infrastructure.external.aichat.dto;

import com.storix.domain.domains.works.dto.WorksAiDocument;

import java.util.List;

public record AiServerIndexRequest(

        List<WorksAiDocument> upserts,

        List<Long> deleteWorkIds
) {
    public static final int MAX_SIZE = 500;
}
