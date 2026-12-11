package com.example.service.domain.dailyApplicaion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "내 일상 목록 응답 DTO")
public class DailyMyListResponseDTO {

    @Schema(description = "일상 ID", example = "1")
    Long dailyId;

    @Schema(description = "대표 이미지 URL")
    String imageUrl;

    @Schema(description = "이미지 개수", example = "3")
    Integer imageCount;

    @Schema(description = "작성일시", example = "2026-05-01T19:30:00")
    LocalDateTime createdAt;

}
