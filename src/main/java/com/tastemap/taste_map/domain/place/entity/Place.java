package com.tastemap.taste_map.domain.place.entity;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.place.dto.PlaceRequestDto;
import com.tastemap.taste_map.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Place extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    private String memo;

    private Double latitude;

    private Double longitude;

    private String category;

    private Integer rating;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isPublic = false;

    public void update(PlaceRequestDto dto) {
        this.name = dto.getName();
        this.address = dto.getAddress();
        this.latitude = dto.getLatitude();
        this.longitude = dto.getLongitude();
        this.category = dto.getCategory();
        this.memo = dto.getMemo();
        this.rating = dto.getRating();
        this.isPublic = dto.getIsPublic();
    }
}
