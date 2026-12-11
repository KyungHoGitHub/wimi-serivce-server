package com.example.service.domain.groupMember;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "GroupMember", description = "그룹 멤버 API")
@RestController
@RequiredArgsConstructor
public class GroupMemberController {
    private final GroupMemberService groupMemberService;

    @Operation(summary = "그룹 멤버 목록 조회", description = "그룹에 속한 멤버 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/group-member-list")
    public ResponseEntity<List<GroupMemberResponse>> getGroupMemberList(@Parameter(description = "그룹 ID", example = "1") Long groupId){
        return ResponseEntity.ok(groupMemberService.getGroupMemberList(groupId));
    }

    @Operation(summary = "그룹 탈퇴", description = "로그인한 사용자를 그룹 멤버에서 제외한다.")
    @ApiResponse(responseCode = "200", description = "탈퇴 성공")
    @DeleteMapping("/api/group-member/{groupId}")
    public ResponseEntity<?> deleteGroupMember(@Parameter(description = "그룹 ID", example = "1") @PathVariable("groupId") Long groupId, @AuthenticationPrincipal String userId){
        groupMemberService.deleteGroupMember(groupId,userId);
        return ResponseEntity.ok("success");
    }
}
