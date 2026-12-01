package com.example.service.domain.travel.place;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlaceResponseDTO {

    @Schema(description = "세부 지역 ID", example = "1")
    Long id;

    @Schema(description = "앱 이미지와 매칭하는 코드", example = "chuncheon")
    String code;

    @Schema(description = "서부 지역 이름", example = "북촌 한옥 마을")
    String name;

    @Schema(description = "정렬 순서", example = "1")
    @Column(name="sort_order")
    Integer sortOrder;

    public static PlaceResponseDTO from(Place place) {
        return new PlaceResponseDTO(
                place.getId(),
                place.getCode(),
                place.getName(),
                place.getSortOrder()
        );
    }
}
