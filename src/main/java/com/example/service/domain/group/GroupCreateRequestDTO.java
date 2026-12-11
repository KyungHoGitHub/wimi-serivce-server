package com.example.service.domain.group;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "그룹 생성 요청 DTO")
public class GroupCreateRequestDTO {
    @Schema(description = "그룹 이름", example = "우리 가족")
    private String name;
    @Schema(description = "그룹 소개", example = "가족 일상 공유 그룹")
    private String description;
    @Schema(description = "그룹 카테고리 (FAMILY / FRIEND / PRIVATE)", example = "FAMILY")
    private Category category;
    @Schema(description = "그룹 대표 이미지 URL")
    private String profileImageUrl;
    @Schema(hidden = true) // 서버에서 토큰 사용자로 설정
    private String createdBy;
}
