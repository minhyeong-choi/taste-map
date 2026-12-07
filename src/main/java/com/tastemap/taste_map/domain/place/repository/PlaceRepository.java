package com.tastemap.taste_map.domain.place.repository;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.place.entity.Place;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaceRepository extends JpaRepository<Place, Long> , PlaceRepositoryCustom {

    public List<Place> findByMemberOrderByCreatedAtDesc(Member member);
    @EntityGraph(attributePaths = "member")
    public List<Place> findByIsPublicTrueOrderByCreatedAtDesc();
}

