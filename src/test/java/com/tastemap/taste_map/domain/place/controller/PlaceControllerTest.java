package com.tastemap.taste_map.domain.place.controller;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.member.entity.Role;
import com.tastemap.taste_map.domain.member.repository.MemberRepository;
import com.tastemap.taste_map.domain.place.dto.PlaceRequestDto;
import com.tastemap.taste_map.domain.place.service.PlaceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlaceController.class)
class PlaceControllerTest {

    private static final Long KAKAO_ID = 12345L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PlaceService placeService;

    @MockitoBean
    private MemberRepository memberRepository;

    private OAuth2User kakaoUser() {
        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("id", KAKAO_ID),
                "id"
        );
    }

    @Test
    @DisplayName("POST /api/places 맛집 등록 성공")
    void createPlace_success() throws Exception {
        Member member = Member.builder()
                .kakaoId(KAKAO_ID)
                .nickname("테스트")
                .role(Role.USER)
                .build();

        given(memberRepository.findByKakaoId(KAKAO_ID)).willReturn(Optional.of(member));
        given(placeService.createPlace(any(Member.class), any(PlaceRequestDto.class))).willReturn(1L);

        String json = objectMapper.writeValueAsString(new PlaceRequestDto());

        // when & then
        mockMvc.perform(post("/api/places")
                    .with(oauth2Login().oauth2User(kakaoUser()))   // 로그인 사용자 주입
                    .with(csrf())                                   // 테스트용 기본 보안은 CSRF가 켜져 있음
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1));
    }

}