package com.example.service.domain.foodSpot;

import com.example.service.common.response.CommonResponse;
import com.example.service.common.response.SliceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "FoodSpot", description = "맛집 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/foodSpot")
public class FoodSpotController {

    private final FoodSpotService foodSpotService;

    @Operation(summary = "맛집 목록 조회", description = "키워드로 필터링한 맛집 목록을 페이지 단위(Slice)로 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public ResponseEntity<CommonResponse<SliceResponse<FoodSpotResponseDTO>>> getFoodSpotList(
            @AuthenticationPrincipal String userId,
            @Parameter(description = "검색 키워드 (미입력 시 전체)", example = "국밥") @RequestParam(required = false) String keyword,
            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "10") @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(CommonResponse.success(
                foodSpotService.getFoodSpotList(userId, keyword, page, size)));
    }

    @Operation(summary = "맛집 상세 조회", description = "맛집 ID로 맛집 정보와 메뉴 가격 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "404", description = "맛집을 찾을 수 없음")
    @GetMapping("/{id}")
    public ResponseEntity<CommonResponse<FoodSpotResponseDTO>> getFoodSpot(
            @Parameter(description = "맛집 ID", example = "1") @PathVariable("id") Long foodSpotId,
            @AuthenticationPrincipal String userId
    ) {
        FoodSpotResponseDTO foodSpotResponseDTO = foodSpotService.getFoodSpotDetail(foodSpotId, userId);

        return ResponseEntity.ok(CommonResponse.success(foodSpotResponseDTO));
    }

    @Operation(summary = "맛집 정보 수정", description = "본인이 등록한 맛집 정보와 메뉴 가격 목록을 수정한다.")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @ApiResponse(responseCode = "400", description = "잘못된 요청")
    @ApiResponse(responseCode = "404", description = "맛집이 없거나 본인이 등록한 맛집이 아님")
    @PutMapping("/{id}")
    public ResponseEntity<CommonResponse<Void>> updateFoodSpot(
            @Parameter(description = "맛집 ID", example = "1") @PathVariable("id") Long foodSpotId,
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody FoodSpotRequestDTO requestDTO
    ) {
        foodSpotService.updateFoodSpot(foodSpotId, requestDTO, userId);

        return ResponseEntity.ok(CommonResponse.created(null));
    }

    @Operation(summary = "맛집 등록", description = "새로운 맛집을 등록한다.")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @ApiResponse(responseCode = "400", description = "잘못된 요청")
    @PostMapping()
    public ResponseEntity<CommonResponse<Void>> createFoodSpot(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody FoodSpotRequestDTO requestDTO
    ) {
        foodSpotService.createFoodSpot(requestDTO, userId);
        return ResponseEntity.ok(CommonResponse.created(null));
    }

    @Operation(summary = "맛집 삭제", description = "본인이 등록한 맛집을 삭제한다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse<Void>> deleteFoodSpot(
            @Parameter(description = "맛집 ID", example = "1") @PathVariable("id") Long foodSpotId,
            @AuthenticationPrincipal String userId
    ) {
        foodSpotService.deleteFoodSpot(foodSpotId, userId);
        return ResponseEntity.ok(CommonResponse.success(null));
    }

}
