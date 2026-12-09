package com.tastemap.taste_map.domain.place.dto;

import com.tastemap.taste_map.domain.place.entity.PlaceImage;
import com.tastemap.taste_map.global.file.FileStorage;
import lombok.Getter;

@Getter
public class PlaceImageResponseDto {

    private final Long id;
    private final String url;
    private final String originalName;

    public PlaceImageResponseDto(PlaceImage image) {
        this.id = image.getId();
        this.url = FileStorage.URL_PREFIX + image.getFilePath();
        this.originalName = image.getOriginalName();
    }
}
