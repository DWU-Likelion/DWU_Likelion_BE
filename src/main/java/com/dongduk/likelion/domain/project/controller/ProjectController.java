package com.dongduk.likelion.domain.project.controller;

import com.dongduk.likelion.domain.project.dto.ProjectResponses;
import com.dongduk.likelion.domain.project.service.ProjectService;
import com.dongduk.likelion.global.response.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Project", description = "프로젝트 목록 및 상세 조회")
@ApiResponse(responseCode = "400", description = "잘못된 요청 값", content = @Content(
        mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
        examples = @ExampleObject(value = ApiError.INVALID_REQUEST_EXAMPLE)))
@ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(
        mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
        examples = @ExampleObject(value = ApiError.SERVER_ERROR_EXAMPLE)))
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    @Operation(summary = "프로젝트 목록 조회",
            description = "기수와 ID 내림차순입니다. 예: ?page=0&size=9&generation=14&eventId=1&awarded=true. "
                    + "진출 기록만 있는 프로젝트는 awarded=false로 분류합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ProjectResponses.Page.class),
            examples = {
                @ExampleObject(name = "발표 자료가 있는 프로젝트", value = """
                        {"content":[{"id":1,"teamName":"예시 팀","serviceName":"예시 서비스","generation":14,
                          "eventName":"중앙 해커톤","summary":"서비스 요약","awarded":true,
                          "awards":[{"awardType":"EXCELLENCE","awardName":"우수상"}],
                          "thumbnailUrl":"https://example.com/slide-1.webp",
                          "pptImages":["https://example.com/slide-1.webp","https://example.com/slide-2.webp"],
                          "totalSlides":2}],"page":0,"size":9,"totalElements":1,"totalPages":1,
                          "first":true,"last":true}
                        """),
                @ExampleObject(name = "조회 결과 없음", value = """
                        {"content":[],"page":0,"size":9,"totalElements":0,"totalPages":0,"first":true,"last":true}
                        """)
            }))
    public ProjectResponses.Page findAll(
            @Parameter(description = "0부터 시작하는 페이지 번호", example = "0")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "페이지당 항목 수", example = "9")
            @RequestParam(defaultValue = "9") @Min(1) @Max(50) int size,
            @Parameter(description = "기수 번호", example = "14")
            @RequestParam(required = false) @Positive Integer generation,
            @Parameter(description = "행사 ID", example = "1")
            @RequestParam(required = false) @Positive Long eventId,
            @Parameter(description = "실제 수상 여부", example = "true")
            @RequestParam(required = false) Boolean awarded) {
        return projectService.findAll(page, size, generation, eventId, awarded);
    }

    @GetMapping("/{id}")
    @Operation(summary = "프로젝트 상세 조회",
            description = "팀원, 수상·진출 기록, 발표 슬라이드, 원본 파일 정보와 프로젝트 사진을 반환합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ProjectResponses.Detail.class),
            examples = @ExampleObject(value = """
                    {"id":1,"teamName":"예시 팀","serviceName":"예시 서비스","generation":14,
                     "eventName":"중앙 해커톤","summary":"서비스 요약","description":null,"members":["예시 팀원"],
                     "awarded":false,"awards":[{"awardType":"FINALIST","awardName":"본선 진출"}],
                     "thumbnailUrl":"https://example.com/slide-1.webp",
                     "pptImages":["https://example.com/slide-1.webp"],"totalSlides":1,
                     "presentationFileUrl":"https://example.com/presentation.pdf","presentationFileType":"PDF",
                     "projectPhotos":[]}
                    """)))
    @ApiResponse(responseCode = "404", description = "프로젝트 없음", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
            examples = @ExampleObject(value = """
                    {"code":"NOT_FOUND","message":"요청한 리소스를 찾을 수 없습니다."}
                    """)))
    public ProjectResponses.Detail findById(
            @Parameter(description = "프로젝트 ID", example = "1") @PathVariable @Positive long id) {
        return projectService.findById(id);
    }
}
