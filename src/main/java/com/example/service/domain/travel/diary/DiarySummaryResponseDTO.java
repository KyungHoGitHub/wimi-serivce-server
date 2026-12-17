package com.example.service.domain.travel.diary;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 여행 다이어리 목록 항목 (요약). 본문·서브/서드 섹션은 상세 조회에서 제공한다. */
@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "여행 다이어리 목록 응답 DTO")
public class DiarySummaryResponseDTO {
    @Schema(description = "다이어리 ID", example = "1")
    Long diaryId;

    @Schema(description = "다이어리 제목", example = "북촌 산책")
    String title;

    @Schema(description = "여행 시작일 (yyyy-MM-dd)", example = "2026-05-01")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    LocalDate startDate;

    @Schema(description = "여행 종료일 (yyyy-MM-dd)", example = "2026-05-02")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    LocalDate endDate;

    @Schema(description = "다이어리 템플릿", example = "SIMPLE")
    Template template;

    @Schema(description = "메인 이미지 URL (썸네일)", example = "https://bucket.s3.ap-northeast-2.amazonaws.com/diary/main.png")
    String mainImageUrl;

    @Schema(description = "작성일시", example = "2026-12-16T16:10:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt;

    public static DiarySummaryResponseDTO from(Diary diary) {
        return DiarySummaryResponseDTO.builder()
                .diaryId(diary.getId())
                .title(diary.getTitle())
                .startDate(diary.getStartDate())
                .endDate(diary.getEndDate())
                .template(diary.getTemplate())
                .mainImageUrl(diary.getMainImageUrl())
                .createdAt(diary.getCreatedAt())
                .build();
    }
}
