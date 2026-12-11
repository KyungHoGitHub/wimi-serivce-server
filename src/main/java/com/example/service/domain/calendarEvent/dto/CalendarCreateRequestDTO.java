package com.example.service.domain.calendarEvent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description= "달력 이벤트 생성 요청 DTO")
public class CalendarCreateRequestDTO {

    @Schema(description = "달력 메모", example = "저녁 약속")
    String title;

    @Schema(description = "이벤트 일시", example = "2026-05-01T19:00:00")
    LocalDateTime date;

    @Schema(description = "색상 값", example = "#FF0000")
    String color;
}
