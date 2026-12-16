package com.example.service.domain.travel.diary;

public interface DiaryService {
    /** 지역·장소 코드에 해당하는 장소에 여행 다이어리를 등록하고 생성된 ID를 반환한다. */
    Long createDiary(String regionCode, String placeCode, DiaryRequestDTO requestDTO, String userId);
}
