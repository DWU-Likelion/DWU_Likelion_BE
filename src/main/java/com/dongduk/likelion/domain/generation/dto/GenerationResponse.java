package com.dongduk.likelion.domain.generation.dto;

import com.dongduk.likelion.domain.generation.entity.Generation;
import io.swagger.v3.oas.annotations.media.Schema;

public record GenerationResponse(
        @Schema(example = "3") long id,
        @Schema(description = "기수 번호", example = "14") int number,
        @Schema(description = "활동 연도", example = "2026") int year
) {
    public static GenerationResponse from(Generation generation) {
        return new GenerationResponse(generation.getId(), generation.getNumber(), generation.getYear());
    }
}
