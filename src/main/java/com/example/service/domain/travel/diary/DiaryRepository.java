package com.example.service.domain.travel.diary;

import com.example.service.domain.travel.place.Place;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DiaryRepository extends JpaRepository<Diary, Long> {

    /** 특정 장소에 대한 사용자의 다이어리 목록 (정렬은 Pageable로 지정) */
    Slice<Diary> findByPlaceAndCreatedBy(Place place, String createdBy, Pageable pageable);
}
