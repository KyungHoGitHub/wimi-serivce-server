package com.example.service.domain.group;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Tag(name = "Group", description = "그룹 API")
@RestController
@RequiredArgsConstructor
public class GroupController {
    private final GroupService groupService;

    @Hidden // 미구현 (경로 없음, null 반환)
    @PostMapping
    public ResponseEntity<?> createGroup(@RequestBody GroupCreateRequestDTO requestDTO){

        return null;
    }

    @Operation(summary = "내 그룹 목록 조회", description = "로그인한 사용자가 속한 그룹 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/groups")
    public ResponseEntity<List<GroupListResponseDTO>> allGroups(@AuthenticationPrincipal String userId ){

        return ResponseEntity.ok(groupService.getGroups(userId));
    }

    @Operation(summary = "그룹 상세 조회", description = "그룹 ID로 그룹 정보를 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/groups/{groupId}")
    public ResponseEntity<Group> getGroupDetail(@Parameter(description = "그룹 ID", example = "1") @PathVariable("groupId") Long groupId){
        return ResponseEntity.ok(groupService.getGroupDetail(groupId));
    }

    @Operation(summary = "그룹 삭제", description = "그룹을 삭제한다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @DeleteMapping("/api/group/{groupId}")  // ✅ groupId로 통일
    public ResponseEntity<?> deleteGroup(@Parameter(description = "그룹 ID", example = "1") @PathVariable("groupId") Long groupId, @AuthenticationPrincipal String userId) {
        groupService.deleteGroup(groupId, userId);
        return ResponseEntity.ok("success");
    }

    @Operation(summary = "그룹 정보 수정", description = "그룹 이름, 소개, 대표 이미지를 수정한다. (multipart/form-data)")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @PatchMapping(value="/api/group/modify/{groupId}",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateGroup(@Parameter(description = "그룹 ID", example = "1") @PathVariable("groupId")Long groupId,@ModelAttribute GroupUpdateRequestDTO requestDTO) throws IOException {
        groupService.updateGroup(groupId,requestDTO);
        return ResponseEntity.ok("success");
    }

}
