package com.tastemap.taste_map.global.config;

import com.tastemap.taste_map.domain.place.entity.PlaceCategory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class CategoryModelAdvice {

    @ModelAttribute("categories")
    public List<String> categories() {
        return PlaceCategory.ALL;
    }
}
