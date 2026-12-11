package com.example.service.domain.dailyComment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "댓글 수정 요청 DTO")
public class DailyCommentUpdateRequestDTO {
        @Schema(description = "수정할 댓글 내용", example = "수정된 댓글입니다.")
        private String content;
}
