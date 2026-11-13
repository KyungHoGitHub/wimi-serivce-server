package com.example.service.domain.region;

import java.util.List;

public interface RegionService {
    List<RegionResponseDTO> getRegionList();

    Region getRegionByCode(String regionCode);
}
