package com.example.service.domain.meeting;

import io.swagger.v3.oas.annotations.media.Schema;
import com.example.service.domain.meetingParticipant.MeetingParticipantProjection;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "모임 응답 DTO")
public class MeetingResponseDTO {

    @Schema(description = "모임 ID", example = "1")
    private Long id;
    @Schema(description = "모임 제목", example = "저녁 모임")
    private String title;
    @Schema(description = "모임 내용", example = "강남역에서 저녁 먹어요")
    private String content;
    @Schema(description = "공개 범위")
    private String scope;
    @Schema(description = "그룹 이름", example = "우리 가족")
    private String groupName;
    @Schema(description = "그룹 ID", example = "1")
    private Long groupId;
    @Schema(description = "시작 일시 (yyyy-MM-dd HH:mm)", example = "2026-05-01 19:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime startAt;
    @Schema(description = "종료 일시 (yyyy-MM-dd HH:mm)", example = "2026-05-01 21:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime endAt;
    @Schema(description = "생성자 사용자 ID")
    private String createBy;  // 추가
    @Schema(description = "생성자 닉네임", example = "경호")
    private String nickname;
    @Schema(description = "생성자 프로필 이미지 URL")
    private String imageUrl;
    @Schema(description = "참여자 목록")
    private List<MeetingParticipantProjection> participants;
}
