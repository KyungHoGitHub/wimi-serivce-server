package com.example.service.domain.calendarEvent.dto;

import com.example.service.domain.calendarEvent.CalendarEvent;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "달력 이벤트 응답")
public class CalendarEventResponseDTO {

    @Schema(description = "달력 이벤트 ID", example = "1")
    Long id;

    @Schema(description = "달력 이벤트 메모", example = "저녁 약속")
    String title;

    String color;

    @Schema(description = "생성자", example = "유저 식벽 ID 값")
    String createdBy;

    @Schema(description = "생성 일시", example = "2023-01-01T00:00:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    LocalDateTime createdAt;

    public static CalendarEventResponseDTO from (CalendarEvent calendarEvent) {
        return CalendarEventResponseDTO.builder()
                .id(calendarEvent.getId())
                .title(calendarEvent.getTitle())
                .color(calendarEvent.getColor())
                .createdBy(calendarEvent.getCreatedBy())
                .createdAt(calendarEvent.getCreatedAt())
                .build();
    }
}
