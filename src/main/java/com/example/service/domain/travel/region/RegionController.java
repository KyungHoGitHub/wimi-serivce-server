package com.example.service.domain.travel.region;

import com.example.service.common.response.CommonResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name ="Region", description = "여행 지역 (경기도, 강원도, 서울.. 단위) API")
@RestController
@RequestMapping("/api/regions")
@RequiredArgsConstructor
public class RegionController {

    private final RegionService regionService;

    @Operation(summary = "지역 목록 조회", description= "노출 중인 지역을 정렬 순서대로 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping()
    public ResponseEntity<CommonResponse<List<RegionResponseDTO>>> getRegionList(){
        return ResponseEntity.status(HttpStatus.OK)
                .body(CommonResponse.success(regionService.getRegionList()));
    }


}
