package com.dongduk.likelion.domain.event.controller;

import com.dongduk.likelion.domain.event.dto.EventResponse;
import com.dongduk.likelion.domain.event.service.EventService;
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
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Tag(name = "Event", description = "프로젝트 행사 조회")
public class EventController {

    private final EventService eventService;

    @GetMapping
    @Operation(summary = "행사 목록 조회", description = "개최일 내림차순으로 반환합니다. 개최일이 없는 행사는 마지막에 표시합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(
            mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = EventResponse.class)),
            examples = @ExampleObject(value = """
                    [{"id":1,"name":"중앙 해커톤","eventType":"CENTRAL_HACKATHON","heldAt":null}]
                    """)))
    @ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(
            mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
            examples = @ExampleObject(value = ApiError.SERVER_ERROR_EXAMPLE)))
    public List<EventResponse> findAll() {
        return eventService.findAll();
    }
}
