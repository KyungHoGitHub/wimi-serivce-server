package com.example.service.domain.travel.place;

import com.example.service.common.entity.BaseTimeEntity;
import com.example.service.domain.travel.region.Region;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "place")
@Getter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Place extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "region_id", nullable = false)
    Region region;

    String code;

    String name;

    @Column(name="sort_order")
    Integer sortOrder;

    @Column(name="is_active")
    Boolean isActive;
}
