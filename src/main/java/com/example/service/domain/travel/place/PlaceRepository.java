package com.example.service.domain.travel.place;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaceRepository extends JpaRepository<Place, Long> {
    List<Place> findByRegion_IdAndIsActiveTrueOrderBySortOrderAsc(Long regionId);

    /** 노출 중인 지역에 속한, 노출 중인 장소 조회 (지역-장소 조합이 맞지 않으면 empty) */
    Optional<Place> findByCodeAndIsActiveTrueAndRegion_CodeAndRegion_IsActiveTrue(String placeCode, String regionCode);
}
