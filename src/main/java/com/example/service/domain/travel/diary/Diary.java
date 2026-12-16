package com.example.service.domain.travel.diary;

import com.example.service.common.entity.BaseTimeEntity;
import com.example.service.domain.travel.place.Place;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "trip_diary")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Diary extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Template template;

    @Column(name = "main_image_url", length = 500)
    private String mainImageUrl;

    @Column(name = "main_content", nullable = false, columnDefinition = "TEXT")
    private String mainContent;

    @Column(name = "sub_image_url", length = 500)
    private String subImageUrl;

    @Column(name = "sub_content", columnDefinition = "TEXT")
    private String subContent;

    @Column(name = "third_image_url", length = 500)
    private String thirdImageUrl;

    @Column(name = "third_content", columnDefinition = "TEXT")
    private String thirdContent;

    @Builder
    private Diary(String createdBy, Place place, String title,
                  LocalDate startDate, LocalDate endDate, Template template,
                  String mainImageUrl, String mainContent,
                  String subImageUrl, String subContent,
                  String thirdImageUrl, String thirdContent) {
        validateDates(startDate, endDate);
        validateTemplate(template);
        this.createdBy = createdBy;
        this.place = place;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.template = template;
        this.mainImageUrl = mainImageUrl;
        this.mainContent = mainContent;
        applySections(subImageUrl, subContent, thirdImageUrl, thirdContent);
    }

    /** 수정 (PUT /api/diaries/{id}) */
    public void update(String title, LocalDate startDate, LocalDate endDate,
                       Template template,
                       String mainImageUrl, String mainContent,
                       String subImageUrl, String subContent,
                       String thirdImageUrl, String thirdContent) {
        validateDates(startDate, endDate);
        validateTemplate(template);
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.template = template;
        this.mainImageUrl = mainImageUrl;
        this.mainContent = mainContent;
        applySections(subImageUrl, subContent, thirdImageUrl, thirdContent);
    }

    public boolean isWrittenBy(String userId) {
        return this.createdBy.equals(userId);
    }

    /** 템플릿에 없는 섹션은 저장하지 않음 (DETAIL → SIMPLE로 바꾸면 비워짐) */
    private void applySections(String subImageUrl, String subContent,
                               String thirdImageUrl, String thirdContent) {
        this.subImageUrl   = template.hasSub()   ? subImageUrl   : null;
        this.subContent    = template.hasSub()   ? subContent    : null;
        this.thirdImageUrl = template.hasThird() ? thirdImageUrl : null;
        this.thirdContent  = template.hasThird() ? thirdContent  : null;
    }

    private static void validateDates(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            throw new IllegalArgumentException("여행 종료일은 시작일보다 빠를 수 없습니다.");
        }
    }

    private static void validateTemplate(Template template) {
        if (template == null) {
            throw new IllegalArgumentException("다이어리 템플릿은 필수입니다.");
        }
    }
}
