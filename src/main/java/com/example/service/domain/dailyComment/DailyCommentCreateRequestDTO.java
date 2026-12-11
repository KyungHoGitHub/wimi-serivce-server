package com.example.service.domain.dailyComment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "댓글 작성 요청 DTO")
public class DailyCommentCreateRequestDTO {
    @Schema(description = "댓글 내용", example = "멋져요!")
    private String content;
    @Schema(description = "부모 댓글 ID (대댓글일 때만 입력)")
    private Long parentId;
}
