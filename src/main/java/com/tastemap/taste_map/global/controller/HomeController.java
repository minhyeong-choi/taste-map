package com.tastemap.taste_map.global.controller;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.member.repository.MemberRepository;
import com.tastemap.taste_map.domain.place.service.PlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final MemberRepository memberRepository;
    private final PlaceService placeService;

    @GetMapping("/")
    public String home(@AuthenticationPrincipal OAuth2User principal, Model model) {
        if(principal != null) {

            Member member = memberRepository.findByKakaoId(Long.valueOf(principal.getName()))
                                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
            model.addAttribute("nickname", member.getNickname());
            model.addAttribute("places", placeService.getMyPlaces(member));
        }
        return "index";
    }

}
