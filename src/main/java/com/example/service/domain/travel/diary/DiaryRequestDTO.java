package com.example.service.domain.travel.diary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "여행 다이어리 등록 요청 DTO")
public class DiaryRequestDTO {
    @Schema(description = "장소 코드", example = "bukchon")
    String place;

    @Schema(description = "다이어리 제목", example = "북촌 산책")
    String title;

    @Schema(description = "여행 시작 일시", example = "2026-05-01T09:00:00")
    LocalDateTime startDate;

    @Schema(description = "여행 종료 일시", example = "2026-05-02T18:00:00")
    LocalDateTime endDate;

    @Schema(description = "다이어리 템플릿 종류")
    String template;

    @Schema(description = "메인 이미지 URL")
    String mainImageUrl;

    @Schema(description = "메인 본문")
    String mainContent;

    @Schema(description = "서브 이미지 URL")
    String subImageUrl;

    @Schema(description = "서브 본문")
    String subContent;
}
