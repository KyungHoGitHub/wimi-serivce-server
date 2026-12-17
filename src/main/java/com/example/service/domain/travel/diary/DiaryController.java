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

    @Operation(summary = "여행 다이어리 수정",
            description = "로그인한 사용자가 작성한 다이어리를 수정한다. (multipart/form-data) "
                    + "텍스트·날짜·템플릿은 전체 값을 보낸다. 이미지는 섹션별로 새 파일을 보내면 교체, "
                    + "remove*Image=true면 삭제, 둘 다 없으면 유지한다. 템플릿에서 빠진 섹션은 내용과 이미지가 비워진다.")
    @ApiResponse(responseCode = "200", description = "수정 성공 (수정된 상세 반환)")
    @ApiResponse(responseCode = "400", description = "필수값 누락, 종료일이 시작일보다 빠름, ID 형식 오류 등 잘못된 요청")
    @ApiResponse(responseCode = "404", description = "다이어리가 없거나 본인이 작성한 다이어리가 아님")
    @PutMapping(value = "/travel/diaries/{diaryId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CommonResponse<DiaryResponseDTO>> updateDiary(
            @Parameter(description = "다이어리 ID", example = "1") @PathVariable("diaryId") Long diaryId,
            @Valid @ModelAttribute DiaryUpdateRequestDTO requestDTO,
            @AuthenticationPrincipal String userId){
        return ResponseEntity.ok(CommonResponse.of(SuccessCode.DIARY_UPDATED,
                diaryService.updateDiary(diaryId, requestDTO, userId)));
    }

    @Operation(summary = "여행 다이어리 삭제",
            description = "로그인한 사용자가 작성한 다이어리를 삭제한다. 첨부 이미지는 삭제가 확정된 뒤 S3에서 함께 삭제한다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @ApiResponse(responseCode = "400", description = "다이어리 ID 형식이 잘못됨")
    @ApiResponse(responseCode = "404", description = "다이어리가 없거나 본인이 작성한 다이어리가 아님")
    @DeleteMapping("/travel/diaries/{diaryId}")
    public ResponseEntity<CommonResponse<Void>> deleteDiary(
            @Parameter(description = "다이어리 ID", example = "1") @PathVariable("diaryId") Long diaryId,
            @AuthenticationPrincipal String userId){
        diaryService.deleteDiary(diaryId, userId);
        return ResponseEntity.ok(CommonResponse.of(SuccessCode.DIARY_DELETED, null));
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
