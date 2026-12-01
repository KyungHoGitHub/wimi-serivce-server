package com.example.service.domain.travel.place;

import java.util.List;

public interface PlaceService {
    List<PlaceResponseDTO> getPlaceList(String regionCode);
}
