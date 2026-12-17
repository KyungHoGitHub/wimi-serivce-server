package com.example.service.domain.travel.diary;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * 여행 다이어리 수정 요청 (multipart/form-data).
 * - 텍스트·날짜·템플릿: 전체 값을 다시 보낸다 (PUT).
 * - 이미지(섹션별): 새 파일 → 교체 / remove*Image=true → 삭제 / 둘 다 없음 → 유지.
 * - 템플릿에서 빠진 섹션은 내용·이미지가 모두 비워진다.
 */
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "여행 다이어리 수정 요청 DTO (multipart/form-data)")
public class DiaryUpdateRequestDTO {

    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 100, message = "제목은 100자 이하로 입력해주세요.")
    @Schema(description = "다이어리 제목", example = "북촌 산책", requiredMode = Schema.RequiredMode.REQUIRED)
    String title;

    @NotNull(message = "여행 시작일은 필수입니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "여행 시작일 (yyyy-MM-dd)", example = "2026-05-01", requiredMode = Schema.RequiredMode.REQUIRED)
    LocalDate startDate;

    @NotNull(message = "여행 종료일은 필수입니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "여행 종료일 (yyyy-MM-dd, 시작일 이후)", example = "2026-05-02", requiredMode = Schema.RequiredMode.REQUIRED)
    LocalDate endDate;

    @NotNull(message = "템플릿은 필수입니다.")
    @Schema(description = "다이어리 템플릿 (SIMPLE / BASIC / DETAIL, 대소문자 무관)",
            example = "SIMPLE", requiredMode = Schema.RequiredMode.REQUIRED)
    Template template;

    @NotBlank(message = "메인 본문은 필수입니다.")
    @Schema(description = "메인 본문", example = "한옥 골목을 따라 걸었다.", requiredMode = Schema.RequiredMode.REQUIRED)
    String mainContent;

    @Schema(description = "서브 본문 (BASIC, DETAIL에서만 저장)")
    String subContent;

    @Schema(description = "서드 본문 (DETAIL에서만 저장)")
    String thirdContent;

    @Schema(description = "새 메인 이미지 파일 (보내면 교체)")
    MultipartFile mainImage;

    @Schema(description = "새 서브 이미지 파일 (보내면 교체, BASIC·DETAIL)")
    MultipartFile subImage;

    @Schema(description = "새 서드 이미지 파일 (보내면 교체, DETAIL)")
    MultipartFile thirdImage;

    @Schema(description = "메인 이미지 삭제 여부 (새 파일을 보내면 무시)", example = "false")
    boolean removeMainImage;

    @Schema(description = "서브 이미지 삭제 여부 (새 파일을 보내면 무시)", example = "false")
    boolean removeSubImage;

    @Schema(description = "서드 이미지 삭제 여부 (새 파일을 보내면 무시)", example = "false")
    boolean removeThirdImage;
}
