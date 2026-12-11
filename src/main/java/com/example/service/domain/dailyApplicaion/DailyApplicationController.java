package com.example.service.domain.dailyApplicaion;

import com.example.service.common.response.CommonResponse;
import com.example.service.common.response.SuccessCode;
import com.example.service.domain.daily.dto.DailyCreateRequestDTO;
import com.example.service.domain.daily.dto.DailyCreateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Daily", description = "일상 API")
@RestController
@RequiredArgsConstructor
public class DailyApplicationController {
    private final DailyApplicationService dailyApplicationService;

    @Operation(summary = "일상 생성", description = "새로운 일상을 생성합니다.")
    @ApiResponse(responseCode = "201", description = "생성 성공")
    @ApiResponse(responseCode = "400", description = "잘못된 요청")
    @PostMapping(value = "/api/daily", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CommonResponse<DailyCreateResponse>> createDaily(@AuthenticationPrincipal String userId, @Valid @ModelAttribute DailyCreateRequestDTO requestDTO) {
        return ResponseEntity.status(SuccessCode.DAILY_CREATED.getStatus())
                .body(CommonResponse.of(SuccessCode.DAILY_CREATED, dailyApplicationService.createDaily(requestDTO, userId)));
    }

    @Operation(summary = "일상 목록 조회", description = "일상 목록을 최신순으로 페이지 단위 반환한다. groupId를 주면 해당 그룹의 일상만 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/daily")
    public ResponseEntity<Page<DailyResponseDTO>> getDailyList(
            @AuthenticationPrincipal String userId,
            @Parameter(description = "그룹 ID (미입력 시 전체)", example = "1") @RequestParam(required = false) Long groupId,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(dailyApplicationService.getDailyList(userId, groupId,pageable));
    }

    @Operation(summary = "일상 상세 조회", description = "일상 ID로 일상 상세 정보를 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/daily/{dailyId}")
    public ResponseEntity<DailyResponseDTO> getDailyDetail(@Parameter(description = "일상 ID", example = "1") @PathVariable("dailyId") Long dailyId,
                                                           @AuthenticationPrincipal String userId) {
        return ResponseEntity.ok(dailyApplicationService.getDailyDetail(dailyId, userId));
    }

    @Operation(summary = "내 일상 목록 조회", description = "로그인한 사용자가 작성한 일상 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/api/daily/mylist")
    public ResponseEntity<List<DailyMyListResponseDTO>> getDailyMyList (@AuthenticationPrincipal String userId){
        return ResponseEntity.ok(dailyApplicationService.getDailyMyList(userId));
    }
}
