package com.example.service.domain.travel.region;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegionRepository extends JpaRepository<Region, Long> {
    List<Region> findByIsActiveTrueOrderBySortOrderAsc();
    Optional<Region> findByCodeAndIsActiveTrue(String code);
}