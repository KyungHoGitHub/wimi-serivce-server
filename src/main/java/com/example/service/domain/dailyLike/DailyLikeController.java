package com.example.service.domain.dailyLike;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "DailyLike", description = "일상 좋아요 API")
@RestController
@RequiredArgsConstructor
public class DailyLikeController {
    private final DailyLikeService dailyLikeService;

    @Operation(summary = "좋아요 수 조회", description = "일상의 좋아요 수를 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공 (좋아요 수 숫자 반환)")
    @GetMapping("/api/daily/{id}/like")
    public ResponseEntity<?> getDailyLikes(@Parameter(description = "일상 ID", example = "1") @PathVariable Long id, @AuthenticationPrincipal String userId){
        Long likeCount  = dailyLikeService.getDailyLikeCount(id);
        return ResponseEntity.ok(likeCount);
    }

    @Operation(summary = "좋아요 등록", description = "일상에 좋아요를 등록한다.")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @PostMapping("/api/daily/{id}/like")
    public ResponseEntity<?> createDailyLike(@Parameter(description = "일상 ID", example = "1") @PathVariable Long id, @AuthenticationPrincipal String userId){

        return ResponseEntity.ok(dailyLikeService.createDailyLike(id,userId));
    }
}
