package com.tastemap.taste_map.domain.place.dto;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.place.entity.Place;
import com.tastemap.taste_map.domain.place.entity.PlaceImage;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class PlaceResponseDto {
    private Long id;
    private Long memberId;
    private String nickname;
    private String name;
    private String address;
    private Double latitude;
    private Double longitude;
    private String category;
    private String memo;
    private Integer rating;
    private Boolean isPublic;
    private LocalDateTime createdAt;
    private List<PlaceImageResponseDto> images;
    private String thumbnailUrl;

    public PlaceResponseDto(Place place) {
        this.id = place.getId();
        this.memberId = place.getMember().getId();
        this.nickname = place.getMember().getNickname();
        this.name = place.getName();
        this.address = place.getAddress();
        this.latitude = place.getLatitude();
        this.longitude = place.getLongitude();
        this.category = place.getCategory();
        this.memo = place.getMemo();
        this.rating = place.getRating();
        this.isPublic = place.getIsPublic();
        this.createdAt = place.getCreatedAt();
        this.images = place.getImages().stream()
                .map(PlaceImageResponseDto::new)
                .toList();
        // 첫 번째 사진(가장 먼저 올린 사진)을 대표 사진으로
        this.thumbnailUrl = images.isEmpty() ? null : images.get(0).getUrl();
    }
}
