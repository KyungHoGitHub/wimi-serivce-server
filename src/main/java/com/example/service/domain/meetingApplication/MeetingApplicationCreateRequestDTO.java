package com.example.service.domain.meetingApplication;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Schema(description = "모임 생성 요청 DTO")
public class MeetingApplicationCreateRequestDTO {
    @Schema(description = "모임 제목", example = "저녁 모임")
    String title;
    @Schema(description = "이름")
    String name;
    @Schema(description = "모임 내용", example = "강남역에서 저녁 먹어요")
    String content;
    @Schema(description = "시작 일시", example = "2026-05-01T19:00:00")
    LocalDateTime startDate;
    @Schema(description = "종료 일시", example = "2026-05-01T21:00:00")
    LocalDateTime endDate;
    @Schema(hidden = true) // 서버에서 토큰 사용자로 설정
    String createdUserId;
    @Schema(description = "그룹 ID", example = "1")
    Long groupId;                          // 단일 그룹
    @Schema(description = "참여자 사용자 ID 목록")
    List<String>   memberIds;      // 참여자 여러명
}
