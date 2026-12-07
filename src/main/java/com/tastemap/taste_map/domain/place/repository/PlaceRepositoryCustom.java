package com.tastemap.taste_map.domain.place.repository;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.place.entity.Place;

import java.util.List;

public interface PlaceRepositoryCustom {

    List<Place> searchMyPlaces(Member member, String keyword, String category);

    List<Place> searchPublicPlaces(String keyword, String category);

}
