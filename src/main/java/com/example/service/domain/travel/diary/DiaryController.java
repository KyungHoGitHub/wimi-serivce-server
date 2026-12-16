package com.example.service.domain.travel.diary;

import com.example.service.common.response.CommonResponse;
import com.example.service.common.response.SuccessCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

    @Operation(summary = "여행 다이어리 등록",
            description = "지역·장소 코드에 해당하는 장소에 여행 다이어리를 등록한다. (multipart/form-data) 이미지는 서버에서 S3에 업로드하며, 템플릿에 없는 섹션(서브/서드)은 저장·업로드하지 않는다.")
    @ApiResponse(responseCode = "201", description = "등록 성공")
    @ApiResponse(responseCode = "400", description = "필수값 누락, 종료일이 시작일보다 빠름 등 잘못된 요청")
    @ApiResponse(responseCode = "404", description = "존재하지 않거나 노출되지 않는 지역/장소, 또는 지역에 속하지 않는 장소")
    @PostMapping(value = "/travel/{regionCode}/{placeCode}/diaries", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CommonResponse<DiaryCreateResponseDTO>> createDiary(
            @Parameter(description = "지역 코드", example = "seoul") @PathVariable("regionCode") String regionCode,
            @Parameter(description = "장소 코드", example = "bukchon") @PathVariable("placeCode") String placeCode,
            @Valid @ModelAttribute DiaryRequestDTO requestDTO,
            @AuthenticationPrincipal String userId){
        Long diaryId = diaryService.createDiary(regionCode, placeCode, requestDTO, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CommonResponse.of(SuccessCode.DIARY_CREATED, new DiaryCreateResponseDTO(diaryId)));
    }
}
