package com.example.service.domain.dailyApplicaion;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "일상 응답 DTO")
public class DailyResponseDTO {
    @Schema(description = "일상 ID", example = "1")
    private Long id;
    @Schema(description = "제목")
    private String title;
    @Schema(description = "이름")
    private String name;
    @Schema(description = "일상 내용", example = "새로운 일상의 시작입니다.")
    private String content;
    @Schema(description = "대표 이미지 URL")
    private String imageUrl;
    @Schema(description = "썸네일 이미지 URL")
    private String thumbnailUrl;
    @Schema(description = "이미지 목록")
    private List<ImageDTO> images;
    @Schema(description = "작성일시 (yyyy-MM-dd HH:mm)", example = "2026-05-01 19:30")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createdAt;
    @Schema(description = "댓글 수", example = "3")
    private Long commentCount;  // 추가
    @Schema(description = "좋아요 수", example = "5")
    private Long likeCount;     // 추가
    @Schema(description = "로그인 사용자가 작성자인지 여부", example = "true")
    private boolean isOwner;
    @Schema(description = "작성자 닉네임", example = "경호")
    private String authorNickname;
    @Schema(description = "작성자 프로필 이미지 URL")
    private String authorImageUrl;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImageDTO {  // ✅ static 필수
        @Schema(description = "이미지 URL")
        private String url;
        @Schema(description = "이미지 순서", example = "1")
        private Long orderIndex;
    }
}