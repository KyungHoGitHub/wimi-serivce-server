package com.example.service.domain.groupApplicaion;

import com.example.service.domain.group.GroupCreateRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Group", description = "그룹 API")
@RestController
@RequiredArgsConstructor
public class GroupApplicationController {
    private final GroupApplicationService groupApplicationService;

    @Operation(summary = "그룹 생성", description = "그룹을 생성하고 생성자를 그룹 멤버로 등록한다.")
    @ApiResponse(responseCode = "200", description = "생성 성공")
    @PostMapping("/api/group/group-member")
    ResponseEntity<?> createGroupAndGroupMember(
            @RequestBody GroupCreateRequestDTO requestDTO,
            @AuthenticationPrincipal String userId) {
        requestDTO.setCreatedBy(userId);
        groupApplicationService.createGroup(requestDTO);
        return ResponseEntity.ok("suceess");
    }
}
