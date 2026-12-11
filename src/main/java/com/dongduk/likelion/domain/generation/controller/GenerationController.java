package com.dongduk.likelion.domain.generation.controller;

import com.dongduk.likelion.domain.generation.dto.GenerationResponse;
import com.dongduk.likelion.domain.generation.service.GenerationService;
import com.dongduk.likelion.global.response.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/generations")
@RequiredArgsConstructor
@Tag(name = "Generation", description = "기수 조회")
public class GenerationController {

    private final GenerationService generationService;

    @GetMapping
    @Operation(summary = "기수 목록 조회", description = "기수 번호가 큰 순서대로 반환합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(
            mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = GenerationResponse.class)),
            examples = @ExampleObject(value = """
                    [{"id":3,"number":14,"year":2026},{"id":2,"number":13,"year":2025},
                     {"id":1,"number":12,"year":2024}]
                    """)))
    @ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
            examples = @ExampleObject(value = ApiError.SERVER_ERROR_EXAMPLE)))
    public List<GenerationResponse> findAll() {
        return generationService.findAll();
    }
}
