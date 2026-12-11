package com.example.service.domain.foodSpot;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
@Builder
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "맛집 등록/수정 요청 DTO")
public class FoodSpotRequestDTO {
    @NotBlank
    @Schema(description = "대표 이미지 S3 키", example = "foodspot/1f2e3d4c.jpg")
    String imageKey;

    @NotBlank
    @Schema(description = "맛집 이름", example = "을지로 국밥")
    String name;

    @NotBlank
    @Schema(description = "대표 메뉴", example = "순대국밥")
    String menu;

    @NotBlank
    @Schema(description = "주소", example = "서울 중구 을지로 123")
    String address;

    @Schema(description = "위도", example = "37.5665")
    Double lat;

    @Schema(description = "경도", example = "126.9780")
    Double lng;

    @Schema(description = "한줄 리뷰", example = "국물이 진해요")
    String review;

    @Valid
    @Builder.Default
    @Schema(description = "메뉴 가격 목록")
    List<MenuPriceRequestDto> menuPrices = new ArrayList<>();

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class MenuPriceRequestDto {

        @NotBlank
        @Schema(description = "메뉴 이름", example = "순대국밥")
        String name;

        @NotNull
        @Min(0)
        @Schema(description = "가격 (원, 0 이상)", example = "10000")
        Integer price;

        @NotNull
        @Schema(description = "노출 순서", example = "1")
        Integer orderIndex;
    }
}

