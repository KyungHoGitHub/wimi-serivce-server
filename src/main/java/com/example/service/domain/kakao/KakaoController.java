package com.example.service.domain.kakao;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Kakao", description = "카카오 지도 API")
@RestController
@RequiredArgsConstructor
public class KakaoController {
    private final KakaoService kakaoService;

    @Operation(summary = "좌표로 주소 조회", description = "위도·경도로 카카오 주소 변환 API를 호출한다. (현재 변환 결과는 반환하지 않고 success만 반환)")
    @ApiResponse(responseCode = "200", description = "호출 성공")
    @GetMapping("/api/kakao/geocode/reverse")
    public ResponseEntity<?> getGeoLocation(
            @Parameter(description = "위도", example = "37.5665") @RequestParam String lat,
            @Parameter(description = "경도", example = "126.9780") @RequestParam String lng
    ) {
        kakaoService.getAddressFromCoords(lat, lng);
        return ResponseEntity.ok("success");
    }
}
