package com.tastemap.taste_map.global.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class UploadExceptionAdvice {

    @ExceptionHandler(MaxUploadSizeExceededException .class)
    public String handleMaxUploadSize(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        // addFlashAttribute : redirect 한 "다음 화면 한 번"에만 값을 전달 (세션에 잠깐 보관 후 자동 삭제)
        // 이름을 7단계와 같은 imageError 로 맞춰서, 템플릿은 하나의 문구 자리만 있으면 돼요.
        redirectAttributes.addFlashAttribute("imageError",
                "사진 용량이 너무 커요. 한 장에 10MB, 합쳐서 50MB 까지 올릴 수 있어요.");
        return "redirect:" + request.getServletPath();
    }
}
