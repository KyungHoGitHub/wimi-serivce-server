package com.example.service.domain.meetingApplication;

import com.example.service.domain.meeting.MeetingResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Meeting", description = "모임 API")
@RestController
@RequiredArgsConstructor
public class MeetingApplicationController {
    private final MeetingApplicationService meetingApplicationService;

    @Operation(summary = "모임 생성", description = "그룹에 모임을 생성하고 참여자를 등록한다.")
    @ApiResponse(responseCode = "200", description = "생성 성공")
    @PostMapping("/api/meeting")
    public ResponseEntity<?> createMeetingApplication(@RequestBody MeetingApplicationCreateRequestDTO requestDTO,
                                                      @AuthenticationPrincipal String userId){
        requestDTO.setCreatedUserId(userId);
        meetingApplicationService.createMeetingApplication(requestDTO);
        return ResponseEntity.ok("success");

    }

    @Operation(summary = "모임 목록 조회", description = "로그인한 사용자의 모임 목록을 반환한다. limit을 주면 앞에서부터 해당 개수만 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/meetings")
    public ResponseEntity<List<MeetingResponseDTO>> getMeetingList(@AuthenticationPrincipal String userId,
                                                                   @Parameter(description = "최대 반환 개수 (미입력 시 전체)", example = "5") @RequestParam(required = false) Integer limit){
        List<MeetingResponseDTO> result = meetingApplicationService.getMeetingList(userId);

        if(limit != null){
            return ResponseEntity.ok(result.stream().limit(limit).collect(Collectors.toList()));
        }
        return ResponseEntity.ok(result);
    }

}
