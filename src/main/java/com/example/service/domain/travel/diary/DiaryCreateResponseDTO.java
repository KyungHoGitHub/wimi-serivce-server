package com.example.service.domain.travel.diary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "여행 다이어리 등록 응답 DTO")
public class DiaryCreateResponseDTO {
    @Schema(description = "생성된 다이어리 ID", example = "1")
    Long diaryId;
}
