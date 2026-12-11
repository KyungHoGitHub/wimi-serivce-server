package com.example.service.domain.groupInvite;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "GroupInvite", description = "그룹 초대 API")
@RestController
@RequiredArgsConstructor
public class GroupInviteController {

    private final GroupInviteService groupInviteService;

    @Operation(summary = "그룹 초대", description = "사용자를 그룹에 초대한다.")
    @ApiResponse(responseCode = "200", description = "초대 성공")
    @PostMapping("/api/group/invite")
     public ResponseEntity<?> inviteMember(@RequestBody GroupInviteCreateRequestDTO requestDTO, @AuthenticationPrincipal String userId){
        requestDTO.setInvitedBy(userId);
        groupInviteService.createGroupInvite(requestDTO);
        return ResponseEntity.ok("success");
    }

    @Operation(summary = "그룹 초대 수락", description = "받은 그룹 초대를 수락한다.")
    @ApiResponse(responseCode = "200", description = "수락 성공")
    @PatchMapping("api/group-invite/{inviteId}/accept")
    public ResponseEntity<?> acceptGroupInvite(@Parameter(description = "초대 ID", example = "1") @PathVariable("inviteId") Long inviteId, @AuthenticationPrincipal String userId){
        groupInviteService.acceptGroupInvite(inviteId,userId);
        return ResponseEntity.ok("success");
    }

    @Operation(summary = "그룹 초대 거절", description = "받은 그룹 초대를 거절한다. (미구현: 처리 없이 success 반환)")
    @ApiResponse(responseCode = "200", description = "거절 성공")
    @PatchMapping("api/group-invite/{inviteId}/reject")
    public ResponseEntity<?> rejectGroupInvite(@Parameter(description = "초대 ID", example = "1") @PathVariable("inviteId") Long inviteId, @AuthenticationPrincipal String userId){

        return ResponseEntity.ok("success");
    }
}
