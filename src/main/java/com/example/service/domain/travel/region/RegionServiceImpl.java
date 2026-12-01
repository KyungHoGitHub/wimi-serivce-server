package com.example.service.domain.travel.region;

import com.amazonaws.services.kms.model.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegionServiceImpl implements RegionService{
    private final RegionRepository regionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RegionResponseDTO> getRegionList() {
        return regionRepository.findByIsActiveTrueOrderBySortOrderAsc().stream()
                .map(RegionResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Region getRegionByCode(String regionCode) {
        return regionRepository.findByCodeAndIsActiveTrue(regionCode)
                .orElseThrow(() -> new NotFoundException("지역을 찾을 수 없습니다: " + regionCode)); // 프로젝트 예외로
    }
}
