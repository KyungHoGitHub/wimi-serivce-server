package com.example.service.domain.place;

import java.util.List;

public interface PlaceService {
    List<PlaceResponseDTO> getPlaceList(String regionCode);
}
