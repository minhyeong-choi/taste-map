package com.tastemap.taste_map.domain.place.entity;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.place.dto.PlaceRequestDto;
import com.tastemap.taste_map.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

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

    @OneToMany(mappedBy = "place", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    @Builder.Default
    private List<PlaceImage> images = new ArrayList<>();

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

    public void addImage(String filePath, String originalName) {
        this.images.add(PlaceImage.builder()
                .place(this)
                .filePath(filePath)
                .originalName(originalName)
                .build());

    }

    public List<String> removeImages(Collection<Long> imageIds) {
        List<String> removedPaths = images.stream()
                .filter(img -> imageIds.contains(img.getId()))
                .map(PlaceImage::getFilePath)
                .toList();
        images.removeIf(img -> imageIds.contains(img.getId()));
        return removedPaths;
    }
}
