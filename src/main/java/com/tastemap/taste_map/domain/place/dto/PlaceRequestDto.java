package com.tastemap.taste_map.domain.place.dto;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.place.entity.Place;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

/*
 * 클라이언트가 맛집을 등록/수정할 때 보내는 데이터
 */
@Getter
@NoArgsConstructor
public class PlaceRequestDto {

    @NotBlank(message = "가게 이름을 입력해주세요.")
    private String name;
    @NotBlank(message = "주소를 입력해주세요.")
    private String address;

    private Double latitude;
    private Double longitude;
    private String category;
    private String memo;

    @Min(value = 1, message = "평점은 1~5 사이여야 합니다.")
    @Max(value = 5, message = "평점은 1~5 사이여야 합니다.")
    private Integer rating;
    private Boolean isPublic = false;

    public Place toEntity(Member member) {
        return Place.builder()
                .member(member)
                .name(name)
                .address(address)
                .latitude(latitude)
                .longitude(longitude)
                .category(category)
                .memo(memo)
                .rating(rating)
                .isPublic(isPublic)
                .build();
    }

    public static PlaceRequestDto from(PlaceResponseDto place){
        PlaceRequestDto dto = new PlaceRequestDto();
        dto.name = place.getName();
        dto.address = place.getAddress();
        dto.latitude = place.getLatitude();
        dto.longitude = place.getLongitude();
        dto.category = place.getCategory();
        dto.memo = place.getMemo();
        dto.rating = place.getRating();
        dto.isPublic = place.getIsPublic();
        return dto;
    }
}
