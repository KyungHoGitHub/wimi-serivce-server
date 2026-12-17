package com.example.service.domain.travel.diary;

import com.example.service.common.response.CommonResponse;
import com.example.service.common.response.SliceResponse;
import com.example.service.common.response.SuccessCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Diary", description = "여행 다이어리 API")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DiaryController {
    private final DiaryService diaryService;

    @Operation(summary = "여행 다이어리 목록 조회",
            description = "지역·장소 코드에 해당하는 장소에서 로그인한 사용자가 작성한 다이어리 목록을 최신 작성순으로 페이지 단위(Slice)로 반환한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "404", description = "존재하지 않거나 노출되지 않는 지역/장소, 또는 지역에 속하지 않는 장소")
    @GetMapping("/travel/{regionCode}/{placeCode}/diaries")
    public ResponseEntity<CommonResponse<SliceResponse<DiarySummaryResponseDTO>>> getDiaryList(
            @Parameter(description = "지역 코드", example = "seoul") @PathVariable("regionCode") String regionCode,
            @Parameter(description = "장소 코드", example = "bukchon") @PathVariable("placeCode") String placeCode,
            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기 (최대 50)", example = "10") @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal String userId){
        return ResponseEntity.ok(CommonResponse.success(
                diaryService.getDiaryList(regionCode, placeCode, userId, page, size)));
    }

    @Operation(summary = "여행 다이어리 상세 조회",
            description = "로그인한 사용자가 작성한 다이어리의 상세 정보를 반환한다. 템플릿에 없는 섹션(서브/서드)은 null이다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "400", description = "다이어리 ID 형식이 잘못됨")
    @ApiResponse(responseCode = "404", description = "다이어리가 없거나 본인이 작성한 다이어리가 아님")
    @GetMapping("/travel/diaries/{diaryId}")
    public ResponseEntity<CommonResponse<DiaryResponseDTO>> getDiary(
            @Parameter(description = "다이어리 ID", example = "1") @PathVariable("diaryId") Long diaryId,
            @AuthenticationPrincipal String userId){
        return ResponseEntity.ok(CommonResponse.success(diaryService.getDiary(diaryId, userId)));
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
