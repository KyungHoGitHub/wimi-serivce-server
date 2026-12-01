package com.example.service.domain.travel.place;

import com.example.service.domain.travel.region.Region;
import com.example.service.domain.travel.region.RegionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaceServiceImpl implements PlaceService{
    private final PlaceRepository placeRepository;
    private final RegionService regionService;

    @Transactional
    @Override
    public List<PlaceResponseDTO> getPlaceList(String regionCode) {
        Region region = regionService.getRegionByCode(regionCode);
        return placeRepository.findByRegion_IdAndIsActiveTrueOrderBySortOrderAsc(region.getId()).stream()
                .map(PlaceResponseDTO::from)
                .toList();
    }
}
