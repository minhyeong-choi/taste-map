package com.tastemap.taste_map.domain.place.controller;


/*
 * 맛집 화면(HTML)용 컨트롤러
 * - JSON을 주고받는 PlaceController(/api/places)와 역할을 나눔
 */

import com.tastemap.taste_map.domain.member.entity.Member;
import com.tastemap.taste_map.domain.member.repository.MemberRepository;
import com.tastemap.taste_map.domain.place.dto.PlaceRequestDto;
import com.tastemap.taste_map.domain.place.dto.PlaceResponseDto;
import com.tastemap.taste_map.domain.place.service.PlaceService;
import com.tastemap.taste_map.global.file.InvalidImageException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Controller
@RequiredArgsConstructor
@RequestMapping("/places")
public class PlaceViewController {

    private final PlaceService placeService;
    private final MemberRepository memberRepository;

    private Member getCurrentMember(OAuth2User principal) {
        return memberRepository.findByKakaoId(Long.valueOf(principal.getName()))
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
    }

    @InitBinder("form")
    public void initBuilder(WebDataBinder binder) {
        binder.initDirectFieldAccess();
        binder.setAllowedFields("name", "address", "latitude", "longitude", "category", "rating", "memo", "isPublic");
    }

    // ===== 등록 =====

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new PlaceRequestDto());
        return "place/create";
    }

    @PostMapping("/new")
    public String create(@AuthenticationPrincipal OAuth2User principal,
                         @Valid @ModelAttribute("form") PlaceRequestDto form,
                         BindingResult bindingResult,
                         @RequestParam(value = "images", required = false) List<MultipartFile> images,
                         Model model) {
        if(bindingResult.hasErrors()) {
            return "place/create";
        }

        try {
            Long placeId = placeService.createPlace(getCurrentMember(principal), form, images);
            return "redirect:/places/" + placeId;
        } catch (InvalidImageException e) {
            model.addAttribute("imageError", e.getMessage());
            return "place/create";
        }
    }

    // ===== 상세 =====

    @GetMapping("/{id}")
    public String detail(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id, Model model) {
        PlaceResponseDto place = placeService.getPlace(id);
        boolean isOwner = place.getMemberId().equals(getCurrentMember(principal).getId());

        if(!isOwner && !place.getIsPublic()) {
            return "redirect:/";
        }

        model.addAttribute("place", place);
        model.addAttribute("isOwner", isOwner);

        return "place/detail";
    }

    // ===== 수정 =====

    @GetMapping("/{id}/edit")
    public String editForm (@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id, Model model) {
        PlaceResponseDto place = placeService.getPlace(id);

        if(!place.getMemberId().equals(getCurrentMember(principal).getId())) {
            return "redirect:/places/" + id;
        }

        model.addAttribute("placeId", id);
        model.addAttribute("images", place.getImages());
        model.addAttribute("form", PlaceRequestDto.from(place));
        return "place/edit";
    }

    @PostMapping("/{id}/edit")
    public String edit(@AuthenticationPrincipal OAuth2User principal,
                       @PathVariable Long id,
                       @Valid @ModelAttribute("form") PlaceRequestDto form,
                       BindingResult bindingResult,
                       @RequestParam(value = "images", required = false) List<MultipartFile> image,
                       @RequestParam(value = "deleteImageIds", required = false) List<Long> deleteImageIds,
                       Model model) {
        if (bindingResult.hasErrors()) {
            addEditPageAttributes(id, model);
            return "place/edit";
        }

        try {
            placeService.updatePlace(id, getCurrentMember(principal), form, image, deleteImageIds);
        } catch (InvalidImageException e) {
            addEditPageAttributes(id, model);
            model.addAttribute("imageError", e.getMessage());
            return "place/edit";
        }
        return "redirect:/places/" + id;
    }

    private void addEditPageAttributes(Long id, Model model) {
        model.addAttribute("placeId", id);
        // 예외로 트랜잭션이 롤백됐기 때문에, 여기서 다시 조회하면 "수정 전" 사진 목록이 나와요.
        model.addAttribute("images", placeService.getPlace(id).getImages());
    }

    // ===== 삭제 =====

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        placeService.deletePlace(id, getCurrentMember(principal));
        return "redirect:/";
    }
}
