package com.tastemap.taste_map.domain.place.service;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.place.dto.PlaceRequestDto;
import com.tastemap.taste_map.domain.place.dto.PlaceResponseDto;
import com.tastemap.taste_map.domain.place.entity.Place;
import com.tastemap.taste_map.domain.place.entity.PlaceImage;
import com.tastemap.taste_map.domain.place.repository.PlaceRepository;
import com.tastemap.taste_map.global.file.FileStorage;
import com.tastemap.taste_map.global.file.InvalidImageException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlaceService {

    private static final int MAX_IMAGES = 5;
    private static final String IMAGE_DIR = "places";

    private final PlaceRepository placeRepository;
    private final FileStorage fileStorage;

    @Transactional
    public Long createPlace(Member member, PlaceRequestDto dto) {
        return createPlace(member, dto, List.of());
    }

    @Transactional
    public Long createPlace(Member member, PlaceRequestDto dto, List<MultipartFile> images) {
        List<MultipartFile> files = onlyFilled(images);

        if (files.size() > MAX_IMAGES) {
            throw new InvalidImageException("사진은 최대 " + MAX_IMAGES + "장까지 올릴 수 있어요");
        }
        files.forEach(fileStorage::validate);

        Place place = dto.toEntity(member);
        for (MultipartFile file : files) {
            String path = fileStorage.store(file, IMAGE_DIR);
            place.addImage(path, file.getOriginalFilename());
        }
        return placeRepository.save(place).getId();
    }


    public List<PlaceResponseDto> getMyPlaces(Member member) {
        return placeRepository.findByMemberOrderByCreatedAtDesc(member).stream().map(PlaceResponseDto::new).toList();
    }

    public List<PlaceResponseDto> getPublicPlaces() {
        return placeRepository.findByIsPublicTrueOrderByCreatedAtDesc().stream().map(PlaceResponseDto::new).toList();
    }

    public PlaceResponseDto getPlace(Long id) {
        Place place = placeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("맛집을 찾을 수 없습니다."));

        return new PlaceResponseDto(place);
    }

    @Transactional
    public Long updatePlace(Long id, Member member, PlaceRequestDto dto) {
        return updatePlace(id, member, dto, List.of(), List.of());
    }

    @Transactional
    public Long updatePlace(Long id, Member member, PlaceRequestDto dto,
                            List<MultipartFile> newImages, List<Long> deleteImageIds) {
        Place place = placeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("맛집을 찾을 수 없습니다."));

        if (!place.getMember().getId().equals(member.getId())) {
            throw new IllegalArgumentException("본인의 맛집만 수정할 수 있습니다.");
        }

        List<MultipartFile> files = onlyFilled(newImages);
        Set<Long> toDelete = deleteImageIds == null ? Set.of() : new HashSet<>(deleteImageIds);

        long remaining = place.getImages().stream()
                        .filter(img -> !toDelete.contains(img.getId()))
                        .count();
        if (remaining + files.size() > MAX_IMAGES) {
            throw new InvalidImageException(
                    "사진은 최대 " + MAX_IMAGES + "장까지예요. 지금 " + remaining + "장이 남아 있어서 "
                            + (MAX_IMAGES - remaining) + "장만 더 올릴 수 있어요.");
        }

        files.forEach(fileStorage::validate);

        place.update(dto);

        List<String> removedPaths = place.removeImages(toDelete);
        for (MultipartFile file : files) {
            place.addImage(fileStorage.store(file, IMAGE_DIR), file.getOriginalFilename());
        }

        removedPaths.forEach(fileStorage::delete);

        return place.getId();
    }

    @Transactional
    public void deletePlace(Long id, Member member) {
        Place place = placeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("맛집을 찾을 수 없습니다."));

        if (!place.getMember().getId().equals(member.getId())) {
            throw new IllegalArgumentException("본인의 맛집만 삭제할 수 있습니다.");
        }

        List<String> filePaths = place.getImages().stream()
                        .map(PlaceImage::getFilePath)
                        .toList();

        placeRepository.delete(place);
        filePaths.forEach(fileStorage::delete);
    }

    public List<PlaceResponseDto> searchMyPlaces (Member member, String keyword, String category) {
        return placeRepository.searchMyPlaces(member, keyword, category)
                .stream().map(PlaceResponseDto::new).toList();
    }

    public List<PlaceResponseDto> searchPublicPlaces (String keyword, String category) {
        return placeRepository.searchPublicPlaces(keyword, category)
                .stream().map(PlaceResponseDto::new).toList();
    }


    private List<MultipartFile> onlyFilled(List<MultipartFile> files) {
        if (files == null) return List.of();
        return files.stream().filter(f -> f != null && !f.isEmpty()).toList();
    }

}
