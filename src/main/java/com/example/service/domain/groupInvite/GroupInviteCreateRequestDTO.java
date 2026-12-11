package com.example.service.domain.groupInvite;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "그룹 초대 DTO")
public class GroupInviteCreateRequestDTO {

    @Schema(description = "초대 받는 유저 ID", example = "user_id", required = true)
    String invitedUserId;

    @Schema(hidden = true) // 서버에서 토큰 사용자로 설정
    String invitedBy;

    @Schema(description = "그룹 이름", example = "우리 가족")
    String groupName;

    @Schema(description = "상태", example = "pending", required = true)
    Status status;

    @Schema(description = "그룹 ID", example = "1", required = true)
    Long groupId;
}
