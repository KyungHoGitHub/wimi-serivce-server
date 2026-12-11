package com.example.service.domain.travel.diary;

import com.example.service.common.response.CommonResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Diary", description = "여행 다이어리 API")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DiaryController {
    private final DiaryService diaryService;

    @Operation(summary = "여행 다이어리 목록 조회", description = "장소 코드에 해당하는 여행 다이어리 목록을 반환한다. (미구현: 현재 빈 응답 반환)")
    @Parameter(name = "placeCode", in = ParameterIn.PATH, description = "장소 코드", example = "bukchon")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{placeCode}/diary")
    public ResponseEntity<CommonResponse<List<DiaryResponseDTO>>> getDiaryList(){
        return null;
    }

    @Operation(summary = "여행 다이어리 등록", description = "여행 다이어리를 등록한다. (미구현)")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @PostMapping()
    public void createDiary(@RequestBody DiaryRequestDTO requestDTO, @AuthenticationPrincipal String userId){

    }
}
