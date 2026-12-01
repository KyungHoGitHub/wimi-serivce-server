package com.example.service.domain.travel.diary;

import com.example.service.common.response.CommonResponse;
import io.swagger.v3.oas.annotations.Operation;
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

    @Operation(summary = "여행 다이어리 목록 조회", description = "")
    @GetMapping("/{placeCode}/diary")
    public ResponseEntity<CommonResponse<List<DiaryResponseDTO>>> getDiaryList(){
        return null;
    }

    @Operation(summary = "여행 다이어리 등록", description = "여행 > 다이어리 등록 API")
    @PostMapping()
    public void createDiary(@RequestBody DiaryRequestDTO requestDTO, @AuthenticationPrincipal String userId){

    }
}
