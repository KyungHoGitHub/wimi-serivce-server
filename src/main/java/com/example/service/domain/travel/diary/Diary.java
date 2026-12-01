package com.example.service.domain.travel.diary;

import com.example.service.common.entity.BaseTimeEntity;
import com.example.service.domain.travel.place.Place;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "diary")
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Diary extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "created_by")
    String createdBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    Place place;

    String title;

    @Column(name = "start_date")
    LocalDateTime startDate;

    @Column(name = "end_date")
    LocalDateTime endDate;

    @Enumerated(EnumType.STRING)
    Template template;

    @Column(name = "main_image_url")
    String mainImageUrl;

    @Column(name = "main_content")
    String mainContent;

    @Column(name = "sub_image_url")
    String subImageUrl;

    @Column(name = "sub_content")
    String subContent;
}
