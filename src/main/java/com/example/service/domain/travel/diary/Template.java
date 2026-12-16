package com.example.service.domain.travel.diary;

import lombok.RequiredArgsConstructor;

/**
 * 여행 다이어리 템플릿.
 * 템플릿마다 사용하는 섹션(메인/서브/서드)이 다르다.
 */
@RequiredArgsConstructor
public enum Template {
    SIMPLE(false, false), // 메인
    BASIC(true, false),   // 메인 + 서브
    DETAIL(true, true);   // 메인 + 서브 + 서드

    private final boolean sub;
    private final boolean third;

    public boolean hasSub() {
        return sub;
    }

    public boolean hasThird() {
        return third;
    }

    /** 대소문자 구분 없이 템플릿을 찾는다. ("simple", "Simple", "SIMPLE" 모두 허용) */
    public static Template from(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        for (Template template : values()) {
            if (template.name().equalsIgnoreCase(normalized)) {
                return template;
            }
        }
        throw new IllegalArgumentException("지원하지 않는 템플릿입니다: " + value + " (SIMPLE, BASIC, DETAIL)");
    }
}
