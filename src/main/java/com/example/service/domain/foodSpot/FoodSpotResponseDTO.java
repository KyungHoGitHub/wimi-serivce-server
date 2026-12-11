package com.example.service.domain.foodSpot;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "맛집 응답 DTO")
public class FoodSpotResponseDTO {
    @Schema(description = "맛집 ID", example = "1")
    Long id;
    @Schema(description = "맛집 이름", example = "을지로 국밥")
    String name;
    @Schema(description = "대표 메뉴", example = "순대국밥")
    String menu;
    @Schema(description = "주소", example = "서울 중구 을지로 123")
    String address;
    @Schema(description = "한줄 리뷰", example = "국물이 진해요")
    String review;
    @Schema(description = "대표 이미지 S3 키", example = "foodspot/1f2e3d4c.jpg")
    String imageKey;
    @Schema(description = "위도", example = "37.5665")
    Double lat;
    @Schema(description = "경도", example = "126.9780")
    Double lng;
    @Schema(description = "메뉴 가격 목록")
    List<MenuPrice> menuPrices;

    @Schema(description = "등록일 (yyyy-MM-dd)", example = "2026-05-01")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    LocalDateTime createdAt;

    @Getter
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class MenuPrice {
        @Schema(description = "메뉴 ID", example = "1")
        Long id;
        @Schema(description = "메뉴 이름", example = "순대국밥")
        String name;
        @Schema(description = "가격 (원)", example = "10000")
        Integer price;
        @Schema(description = "노출 순서", example = "1")
        Integer orderIndex;
    }

    public static FoodSpotResponseDTO from(FoodSpot e) {
        return FoodSpotResponseDTO.builder()
                .id(e.getId())
                .name(e.getName())
                .menu(e.getMenu())
                .address(e.getAddress())
                .review(e.getReview())
                .imageKey(e.getImageKey())
                .lat(e.getLat())
                .lng(e.getLng())
                .createdAt(e.getCreatedAt())
                .menuPrices(e.getMenus().stream()
                        .map(m -> MenuPrice.builder()
                                .id(m.getId())
                                .name(m.getName())
                                .price(m.getPrice())
                                .orderIndex(m.getOrderIndex())
                                .build())
                        .toList())
                .build();
    }
}
