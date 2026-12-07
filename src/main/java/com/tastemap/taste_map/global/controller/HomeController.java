package com.tastemap.taste_map.global.controller;

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.member.repository.MemberRepository;
import com.tastemap.taste_map.domain.place.dto.PlaceResponseDto;
import com.tastemap.taste_map.domain.place.service.PlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final MemberRepository memberRepository;
    private final PlaceService placeService;

    @GetMapping("/")
    public String home(@AuthenticationPrincipal OAuth2User principal,
                       @RequestParam(defaultValue = "my") String tab,
                       @RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String category,
                       Model model) {
        if(principal == null) {
            return "index";
        }
        Member member = memberRepository.findByKakaoId(Long.valueOf(principal.getName()))
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
        boolean isPublicTab = "public".equals(tab);
        List<PlaceResponseDto> places = isPublicTab ? placeService.searchPublicPlaces(keyword, category) : placeService.searchMyPlaces(member, keyword, category);

        model.addAttribute("nickname", member.getNickname());
        model.addAttribute("memberId", member.getId());          // 공개 탭에서 "내 맛집" 표시용
        model.addAttribute("tab", isPublicTab ? "public" : "my");
        model.addAttribute("keyword", keyword.strip());          // 검색칸에 입력값 그대로 다시 보여주기
        model.addAttribute("category", category);                // 검색 드롭다운 선택 유지
        model.addAttribute("searching", !keyword.isBlank() || !category.isBlank()); // 빈 화면 문구 구분용
        model.addAttribute("places", places);
        return "index";
    }

}
