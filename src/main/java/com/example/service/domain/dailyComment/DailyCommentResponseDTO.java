package com.example.service.domain.dailyComment;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@Schema(description = "댓글 응답 DTO")
public class DailyCommentResponseDTO {
    @Schema(description = "댓글 ID", example = "10")
    private Long id;
    @Schema(description = "작성자 사용자 ID")
    private String userId;
    @Schema(description = "작성자 닉네임", example = "경호")
    private String nickName;        // ← 추가
    @Schema(description = "작성자 프로필 이미지 URL")
    private String profileImageUrl; // ← 추가
    @Schema(description = "댓글 내용", example = "멋져요!")
    private String content;
    @Schema(description = "부모 댓글 ID (최상위 댓글이면 null)")
    private Long parentId;
    @Schema(description = "로그인 사용자가 작성자인지 여부", example = "true")
    private boolean isOwner;
    @Schema(description = "작성일시 (yyyy-MM-dd HH:mm)", example = "2026-05-01 19:30")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createdAt;
}
