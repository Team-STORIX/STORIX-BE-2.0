package com.storix.infrastructure.external.aichat.dto;

import java.util.List;

public record AiServerIndexResponse(

        int indexed,

        int deleted,

        List<Long> failedWorkIds
) {
}
