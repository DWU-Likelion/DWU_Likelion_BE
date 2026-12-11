package com.dongduk.likelion.domain.activity.controller;

import com.dongduk.likelion.domain.activity.dto.ActivityResponses;
import com.dongduk.likelion.domain.activity.service.ActivityService;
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
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/activities")
@RequiredArgsConstructor
@Tag(name = "Activity", description = "활동 목록 및 상세 조회")
@ApiResponse(responseCode = "400", description = "잘못된 요청 값", content = @Content(
        mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
        examples = @ExampleObject(value = ApiError.INVALID_REQUEST_EXAMPLE)))
@ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(
        mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
        examples = @ExampleObject(value = ApiError.SERVER_ERROR_EXAMPLE)))
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping
    @Operation(summary = "활동 목록 조회",
            description = "예: ?category=OT 또는 ?category=OT&generation=14. 기수 내림차순, 카테고리와 활동 표시 순으로 "
                    + "반환합니다. 기수 미지정 활동은 마지막에 오며, 필터에 맞는 활동이 없으면 빈 배열을 반환합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(
            mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = ActivityResponses.ActivitySummary.class)),
            examples = {
                @ExampleObject(name = "활동 예시", value = """
                        [{"id":1,"categoryCode":"OT","categoryName":"OT","generation":14,
                          "title":"동덕 멋사 OT","description":"활동 설명 예시","activityDate":null,"displayMonth":3,
                          "displayOrder":1,"thumbnailUrl":"https://example.com/ot.webp",
                          "images":[{"id":1,"imageUrl":"https://example.com/ot.webp","altText":null,"displayOrder":1}]}]
                        """),
                @ExampleObject(name = "조회 결과 없음", value = "[]")
            }))
    public List<ActivityResponses.ActivitySummary> findAll(
            @Parameter(description = "카테고리 목록에서 반환한 코드", example = "OT")
            @RequestParam(required = false) @Size(min = 1, max = 50) String category,
            @Parameter(description = "기수 번호", example = "14")
            @RequestParam(required = false) @Positive Integer generation) {
        return activityService.findAll(category, generation);
    }

    @GetMapping("/{id}")
    @Operation(summary = "활동 상세 조회", description = "카테고리 정보와 표시 순서대로 정렬된 이미지를 반환합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ActivityResponses.ActivityDetail.class),
            examples = @ExampleObject(value = """
                    {"id":1,"category":{"id":1,"code":"OT","name":"OT","displayOrder":1},"generation":14,
                     "title":"동덕 멋사 OT","description":"활동 설명 예시","activityDate":null,"displayMonth":3,"images":[]}
                    """)))
    @ApiResponse(responseCode = "404", description = "활동 없음", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
            examples = @ExampleObject(value = """
                    {"code":"NOT_FOUND","message":"요청한 리소스를 찾을 수 없습니다."}
                    """)))
    public ActivityResponses.ActivityDetail findById(
            @Parameter(description = "활동 ID", example = "1") @PathVariable @Positive long id) {
        return activityService.findById(id);
    }
}
