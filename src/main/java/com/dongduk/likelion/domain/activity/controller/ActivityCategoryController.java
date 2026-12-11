package com.dongduk.likelion.domain.activity.controller;

import com.dongduk.likelion.domain.activity.dto.ActivityResponses;
import com.dongduk.likelion.domain.activity.service.ActivityService;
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
@RequestMapping("/api/v1/activity-categories")
@RequiredArgsConstructor
@Tag(name = "Activity Category", description = "활동 카테고리 조회")
public class ActivityCategoryController {

    private final ActivityService activityService;

    @GetMapping
    @Operation(summary = "활동 카테고리 목록 조회", description = "표시 순서대로 반환합니다. 반환된 code로 활동을 필터링할 수 있습니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(
            mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = ActivityResponses.Category.class)),
            examples = @ExampleObject(value = """
                    [{"id":1,"code":"OT","name":"OT","displayOrder":1},
                     {"id":2,"code":"REGULAR_SESSION","name":"정기 세션","displayOrder":2}]
                    """)))
    @ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
            examples = @ExampleObject(value = ApiError.SERVER_ERROR_EXAMPLE)))
    public List<ActivityResponses.Category> findAll() {
        return activityService.findCategories();
    }
}
