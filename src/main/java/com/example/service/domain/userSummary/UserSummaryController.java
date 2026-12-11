package com.example.service.domain.userSummary;

import com.example.service.common.response.CommonResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Tag(name = "User", description = "사용자 정보 API")
@RestController
@RequiredArgsConstructor
public class UserSummaryController {
    @Value("${server.url}")
    private String serverUrl;

    @Value("${file.upload-dir}")
    private String uploadDir;
    private final UserSummaryRepository userSummaryRepository;
    private final UserSummaryService userSummaryService;

    @Operation(summary = "내 정보 조회", description = "로그인한 사용자의 정보를 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/my-info")
    public ResponseEntity<?> getMyInfo(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");

        UserSummary userSummary = userSummaryRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("user not found"));

        return ResponseEntity.ok(userSummary);
    }

    @Operation(summary = "프로필 수정", description = "닉네임, 소개, 프로필 이미지를 수정한다. (multipart/form-data)")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @PatchMapping(value = "/api/user/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadProfileImage( @AuthenticationPrincipal String userId, @ModelAttribute UserSummaryUpdateRequestDTO requestDTO) throws IOException {

        System.out.println("nickname: " + requestDTO.getNickname());
        System.out.println("description: " + requestDTO.getDescription());
        System.out.println("profileImage: " + requestDTO.getProfileImage());
        return ResponseEntity.ok(userSummaryService.updateUserProfile(requestDTO, userId));
    }

    @Operation(summary = "전화번호로 사용자 조회", description = "휴대폰 번호로 사용자 정보를 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
    @GetMapping("/api/user-summary/{phoneNumber}")
    public ResponseEntity<UserSummary> getUserSummary(@Parameter(description = "휴대폰 번호", example = "01012341234") @PathVariable("phoneNumber") String phoneNumber) {
        UserSummary user = userSummaryService.getUserSummary(phoneNumber);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "푸시 토큰 저장", description = "로그인한 사용자의 Expo 푸시 토큰을 저장한다.")
    @ApiResponse(responseCode = "200", description = "저장 성공")
    @PostMapping("/api/users/push-token")
    public ResponseEntity<CommonResponse<Void>> savePushToken(
            @AuthenticationPrincipal String userId,
            @RequestBody UserSummaryPushTokenRequestDTO requestDTO){
            userSummaryService.updatePushToken(userId, requestDTO.getPushToken());
        return ResponseEntity.ok(null);
    }
}
