package com.dongduk.likelion.domain.event.dto;

import com.dongduk.likelion.domain.event.entity.Event;
import com.dongduk.likelion.domain.event.entity.EventType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record EventResponse(
        long id,
        String name,
        EventType eventType,
        @Schema(nullable = true, description = "행사 날짜를 알 수 없으면 null") LocalDate heldAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(event.getId(), event.getName(), event.getEventType(), event.getHeldAt());
    }
}
