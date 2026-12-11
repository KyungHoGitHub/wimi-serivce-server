package com.example.service.domain.daily;

import com.example.service.domain.daily.dto.DailyCreateRequestDTO;
import com.example.service.domain.daily.dto.DailyUpdateRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Daily", description = "일상 API")
@RestController
@RequiredArgsConstructor
public class DailyController {
    private final DailyService dailyService;

    @Operation(summary = "일상 생성 (JSON)", description = "JSON 본문으로 일상을 생성한다. 이미지 업로드가 필요하면 multipart 버전을 사용한다.")
    @ApiResponse(responseCode = "200", description = "생성 성공")
    @PostMapping("/api/daily")
    public ResponseEntity<?> createDaily(@RequestBody DailyCreateRequestDTO requestDTO, @AuthenticationPrincipal String userId){
        dailyService.createDaily(requestDTO,userId);
        return ResponseEntity.ok("success");
    }

    @Operation(summary = "일상 수정", description = "일상 내용과 이미지를 수정한다. (multipart/form-data)")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping(value = "/api/daily/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateDaily(@Parameter(description = "일상 ID", example = "1") @PathVariable("id") Long dailyId, @AuthenticationPrincipal String userId ,
                                         @ModelAttribute DailyUpdateRequestDTO requestDTO ){
        dailyService.updateDaily(dailyId,userId,requestDTO);
        return ResponseEntity.ok("success");
    }

    @Operation(summary = "일상 삭제", description = "일상을 삭제한다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @DeleteMapping("/api/daily/{dailyId}")
    public ResponseEntity<?> deleteDaily(@Parameter(description = "일상 ID", example = "1") @PathVariable("dailyId") Long dailyId, @AuthenticationPrincipal String userId){
        dailyService.deleteDaily(dailyId,userId);
        return ResponseEntity.ok("success");
    }
}

