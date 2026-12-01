package com.example.service.domain.travel.place;

import com.example.service.common.response.CommonResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Place", description = "여행 지역 (서울 - 북촌한옥마을, 남산타워 ... 단위) API")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PlaceController {
    private final PlaceService placeService;

    @Operation(summary = "세부 지역 목록 조회", description = "")
    @GetMapping("/{regionCode}/places")
    public ResponseEntity<CommonResponse<List<PlaceResponseDTO>>> getPlaceList(@PathVariable String regionCode){
        return ResponseEntity.status(HttpStatus.OK)
                .body(CommonResponse.success(placeService.getPlaceList(regionCode)));
    }
}
