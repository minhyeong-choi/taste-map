package com.tastemap.taste_map.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class KakaoMapModelAdvice {

    @Value("${kakao.map.js-key}")
    private String kakaoMapJsKey;

    @ModelAttribute("kakaoMapJsKey")
    public String getKakaoMapJsKey() {
        return kakaoMapJsKey;
    }
}
