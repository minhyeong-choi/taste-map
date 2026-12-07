package com.tastemap.taste_map.domain.place.repository;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.place.entity.Place;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.tastemap.taste_map.domain.place.entity.QPlace.place;

@RequiredArgsConstructor
public class PlaceRepositoryImpl implements PlaceRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Place> searchMyPlaces(Member member, String keyword, String category) {
        return queryFactory.selectFrom(place)
                .join(place.member).fetchJoin()
                .where(
                        place.member.eq(member),
                        nameContains(keyword),
                        categoryEq(category)
                )
                .orderBy(place.createdAt.desc())
                .fetch();
    }

    @Override
    public List<Place> searchPublicPlaces(String keyword, String category) {
        return queryFactory.selectFrom(place)
                .join(place.member).fetchJoin()
                .where(
                        place.isPublic.isTrue(),
                        nameContains(keyword),
                        categoryEq(category)
                )
                .orderBy(place.createdAt.desc())
                .fetch();
    }

    private BooleanExpression nameContains(String keyword) {
        return StringUtils.hasText(keyword) ? place.name.containsIgnoreCase(keyword.strip()) : null;
    }

    private BooleanExpression categoryEq(String category) {
        return StringUtils.hasText(category) ? place.category.eq(category) : null;
    }
}
