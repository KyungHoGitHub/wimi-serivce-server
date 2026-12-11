package com.example.service.domain.group;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@Schema(description = "그룹 목록 응답 DTO")
public class GroupListResponseDTO {
    @Schema(description = "그룹 ID", example = "1")
    private Long id;
    @Schema(description = "그룹 이름", example = "우리 가족")
    private String name;
    @Schema(description = "그룹 소개", example = "가족 일상 공유 그룹")
    private String description;
    @Schema(description = "그룹 카테고리 (FAMILY / FRIEND / PRIVATE)", example = "FAMILY")
    private Category category;
    @Schema(description = "그룹 대표 이미지 URL")
    private String profileImageUrl;
    @Schema(description = "그룹 생성자 사용자 ID")
    private String createdBy;
    @Schema(description = "생성일시", example = "2026-05-01T19:30:00")
    private LocalDateTime createdAt;
    @Schema(description = "멤버 수", example = "4")
    private int memberCount; // 추가
}
