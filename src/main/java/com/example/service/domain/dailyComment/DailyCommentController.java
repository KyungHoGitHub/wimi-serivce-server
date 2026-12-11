package com.example.service.domain.dailyComment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "DailyComment", description = "일상 댓글 API")
@RestController
@RequiredArgsConstructor
public class DailyCommentController {

    private final DailyCommentService dailyCommentService;

    @Operation(summary = "댓글 목록 조회", description = "일상에 달린 댓글 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/daily/{dailyId}/comment")
    public ResponseEntity<List<DailyCommentResponseDTO>> getDailyCommentList(
            @Parameter(description = "일상 ID", example = "1") @PathVariable("dailyId") Long dailyId,
            @AuthenticationPrincipal String userId
    ) {
        return ResponseEntity.ok(dailyCommentService.getComments(dailyId,userId));
    }

    @Operation(summary = "댓글 작성", description = "일상에 댓글을 작성한다. parentId를 주면 대댓글로 작성한다.")
    @ApiResponse(responseCode = "200", description = "작성 성공")
    @PostMapping("/api/daily/{dailyId}/comment")
    public ResponseEntity<DailyCommentResponseDTO> createDailyComment(
            @Parameter(description = "일상 ID", example = "1") @PathVariable Long dailyId,
            @RequestBody DailyCommentCreateRequestDTO requestDTO,
            @AuthenticationPrincipal String userId
    ) {
        return ResponseEntity.ok(dailyCommentService.createComment(dailyId, requestDTO, userId));
    }

    @Operation(summary = "댓글 수정", description = "댓글 내용을 수정한다. 경로의 ID는 일상 ID가 아니라 댓글 ID다.")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/api/daily/{commentId}/comment")
    public ResponseEntity<?> updateDailyComment(@Parameter(description = "댓글 ID", example = "10") @PathVariable Long commentId,
                                                @RequestBody DailyCommentUpdateRequestDTO requestDTO,
                                                @AuthenticationPrincipal String userId
    ){
        DailyCommentResponseDTO result = dailyCommentService.updateComment(commentId, requestDTO, userId);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "댓글 삭제", description = "댓글을 삭제한다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @DeleteMapping("/api/daily/{dailyId}/comment/{commentId}")
    public ResponseEntity<?> deleteDailyComment(@Parameter(description = "일상 ID", example = "1") @PathVariable Long dailyId,
                                                @Parameter(description = "댓글 ID", example = "10") @PathVariable Long commentId,
                                                @AuthenticationPrincipal String userId){
        dailyCommentService.deleteComment(commentId,userId);
        return ResponseEntity.ok("success");
    }


}
