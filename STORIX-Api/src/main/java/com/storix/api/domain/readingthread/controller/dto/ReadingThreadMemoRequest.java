package com.storix.api.domain.readingthread.controller.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReadingThreadMemoRequest(
        @NotNull(message = "회차를 입력해주세요.")
        @Min(value = 1, message = "회차는 1화부터 입력할 수 있습니다.")
        @Max(value = 99999, message = "회차는 99999화까지 입력할 수 있습니다.")
        Integer episode,

        @NotBlank(message = "메모를 입력해주세요.")
        @Size(max = 500, message = "메모는 500자까지 가능합니다.")
        String content
) {
}
