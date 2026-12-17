package com.example.service.domain.travel.diary;

import com.example.service.domain.travel.place.Place;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DiaryRepository extends JpaRepository<Diary, Long> {

    /** 특정 장소에 대한 사용자의 다이어리 목록 (정렬은 Pageable로 지정) */
    Slice<Diary> findByPlaceAndCreatedBy(Place place, String createdBy, Pageable pageable);

    /** 사용자 본인의 다이어리 상세 (장소·지역을 함께 조회) */
    @EntityGraph(attributePaths = {"place", "place.region"})
    Optional<Diary> findByIdAndCreatedBy(Long id, String createdBy);
}
