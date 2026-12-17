package com.example.service.domain.travel.diary;

import com.example.service.domain.travel.place.Place;
import com.example.service.domain.travel.region.Region;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 여행 다이어리 상세. 템플릿에 없는 섹션(서브/서드)은 null로 내려간다. */
@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "여행 다이어리 상세 응답 DTO")
public class DiaryResponseDTO {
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

    @Schema(description = "다이어리 템플릿 (SIMPLE: 메인 / BASIC: 메인+서브 / DETAIL: 메인+서브+서드)", example = "SIMPLE")
    Template template;

    @Schema(description = "지역 코드", example = "seoul")
    String regionCode;

    @Schema(description = "지역 이름", example = "서울")
    String regionName;

    @Schema(description = "장소 코드", example = "bukchon")
    String placeCode;

    @Schema(description = "장소 이름", example = "북촌한옥마을")
    String placeName;

    @Schema(description = "메인 이미지 URL")
    String mainImageUrl;

    @Schema(description = "메인 본문", example = "한옥 골목을 따라 걸었다.")
    String mainContent;

    @Schema(description = "서브 이미지 URL (BASIC, DETAIL)")
    String subImageUrl;

    @Schema(description = "서브 본문 (BASIC, DETAIL)")
    String subContent;

    @Schema(description = "서드 이미지 URL (DETAIL)")
    String thirdImageUrl;

    @Schema(description = "서드 본문 (DETAIL)")
    String thirdContent;

    @Schema(description = "작성일시", example = "2026-12-16T16:10:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt;

    @Schema(description = "수정일시", example = "2026-12-16T16:10:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime updatedAt;

    public static DiaryResponseDTO from(Diary diary) {
        Place place = diary.getPlace();
        Region region = place.getRegion();
        return DiaryResponseDTO.builder()
                .diaryId(diary.getId())
                .title(diary.getTitle())
                .startDate(diary.getStartDate())
                .endDate(diary.getEndDate())
                .template(diary.getTemplate())
                .regionCode(region.getCode())
                .regionName(region.getName())
                .placeCode(place.getCode())
                .placeName(place.getName())
                .mainImageUrl(diary.getMainImageUrl())
                .mainContent(diary.getMainContent())
                .subImageUrl(diary.getSubImageUrl())
                .subContent(diary.getSubContent())
                .thirdImageUrl(diary.getThirdImageUrl())
                .thirdContent(diary.getThirdContent())
                .createdAt(diary.getCreatedAt())
                .updatedAt(diary.getUpdatedAt())
                .build();
    }
}
