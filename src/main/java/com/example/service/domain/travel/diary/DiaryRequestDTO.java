package com.example.service.domain.travel.diary;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DiaryRequestDTO {
    String place;

    String title;

    LocalDateTime startDate;

    LocalDateTime endDate;

    String template;

    String mainImageUrl;

    String mainContent;

    String subImageUrl;

    String subContent;
}
