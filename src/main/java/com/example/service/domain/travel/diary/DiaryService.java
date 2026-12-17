package com.example.service.domain.travel.diary;

import com.example.service.common.response.SliceResponse;

public interface DiaryService {
    /** 지역·장소 코드에 해당하는 장소에 여행 다이어리를 등록하고 생성된 ID를 반환한다. */
    Long createDiary(String regionCode, String placeCode, DiaryRequestDTO requestDTO, String userId);

    /** 지역·장소 코드에 해당하는 장소에서 사용자가 작성한 다이어리 목록을 최신순(Slice)으로 반환한다. */
    SliceResponse<DiarySummaryResponseDTO> getDiaryList(String regionCode, String placeCode, String userId, int page, int size);

    /** 사용자 본인의 다이어리 상세를 반환한다. 없거나 본인 것이 아니면 DiaryNotFoundException(404). */
    DiaryResponseDTO getDiary(Long diaryId, String userId);

    /** 사용자 본인의 다이어리를 수정하고 수정된 상세를 반환한다. 없거나 본인 것이 아니면 404. */
    DiaryResponseDTO updateDiary(Long diaryId, DiaryUpdateRequestDTO requestDTO, String userId);

    /** 사용자 본인의 다이어리를 삭제한다. 이미지는 커밋 후 S3에서 삭제한다. 없거나 본인 것이 아니면 404. */
    void deleteDiary(Long diaryId, String userId);
}
