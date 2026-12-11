package com.example.service.domain.notification;

import com.example.service.domain.dailyComment.DailyCommentResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Notification", description = "알림 API")
@RestController
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @Operation(summary = "알림 목록 조회", description = "로그인한 사용자의 알림 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/notifications")
    public ResponseEntity<List<Notification>> getNotifications(@AuthenticationPrincipal String userId) {
        return ResponseEntity.ok(notificationService.getNotifications(userId));
    }


    @Operation(summary = "알림 읽음 처리", description = "알림을 읽음 상태로 변경한다.")
    @ApiResponse(responseCode = "200", description = "처리 성공")
    @PatchMapping("/api/notifications/{id}/read")
    public ResponseEntity<?> readNotification(@Parameter(description = "알림 ID", example = "1") @PathVariable("id") Long id, @AuthenticationPrincipal String userId) {
        notificationService.readNotification(id);
        return ResponseEntity.ok("success");
    }

    @Operation(summary = "읽지 않은 알림 수 조회", description = "로그인한 사용자의 읽지 않은 알림 수를 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공 (숫자 반환)")
    @GetMapping("/api/notifications/unReadCount")

    public ResponseEntity<?> getUnReadCount(@AuthenticationPrincipal String userId) {
        return ResponseEntity.ok(notificationService.getUnreadCount(userId));
    }
}
