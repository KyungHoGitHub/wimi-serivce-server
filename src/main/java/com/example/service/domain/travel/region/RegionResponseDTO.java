package com.example.service.domain.travel.region;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RegionResponseDTO {

    @Schema(description = "지역 ID", example = "1")
    Long id;

    @Schema(description = "앱 이미지와 매칭하는 코드 (변경 불가)", example = "gangwon")
    String code;

    @Schema(description = "지역 이름", example = "강원도")
    String name;

    @Schema(description = "정렬 순서", example = "1")
    Integer sortOrder;

    public static RegionResponseDTO from(Region region) {
        return new RegionResponseDTO(
                region.getId(),
                region.getCode(),
                region.getName(),
                region.getSortOrder()
        );
    }
}