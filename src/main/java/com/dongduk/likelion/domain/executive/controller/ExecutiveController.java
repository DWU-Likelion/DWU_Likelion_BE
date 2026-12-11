package com.dongduk.likelion.domain.executive.controller;

import com.dongduk.likelion.domain.executive.dto.ExecutiveResponse;
import com.dongduk.likelion.domain.executive.service.ExecutiveService;
import com.dongduk.likelion.global.response.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/executives")
@RequiredArgsConstructor
@Tag(name = "Executive", description = "운영진 조회")
public class ExecutiveController {

    private final ExecutiveService executiveService;

    @GetMapping
    @Operation(summary = "운영진 목록 조회",
            description = "기수를 생략하면 전체 운영진을 반환합니다. 예: ?generation=14. "
                    + "최신 기수와 기수 내 표시 순서로 정렬하며, 결과가 없으면 빈 배열을 반환합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(
            mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = ExecutiveResponse.class)),
            examples = {
                @ExampleObject(name = "14기 대표 응답 항목", value = """
                        [{"id":1,"name":"김하희","generation":14,"track":"FE",
                          "position":"PRESIDENT","trackLeader":true,"roleLabel":"대표 · FE 파트장",
                          "profileImageUrl":null,"displayOrder":1}]
                        """),
                @ExampleObject(name = "조회 결과 없음", value = "[]")
            }))
    @ApiResponse(responseCode = "400", description = "잘못된 기수 번호", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
            examples = @ExampleObject(value = ApiError.INVALID_REQUEST_EXAMPLE)))
    @ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
            examples = @ExampleObject(value = ApiError.SERVER_ERROR_EXAMPLE)))
    public List<ExecutiveResponse> findAll(
            @Parameter(description = "조회할 기수 번호", example = "14")
            @RequestParam(required = false) @Positive Integer generation) {
        return executiveService.findAll(generation);
    }
}
