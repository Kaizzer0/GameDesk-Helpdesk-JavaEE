package com.garena.helpdesk.mapper;

import com.garena.helpdesk.dto.FaqDTO;
import com.garena.helpdesk.entity.FaqArticle;

public final class FaqMapper {

    private FaqMapper() {}

    public static FaqDTO toDto(FaqArticle f) {
        return FaqDTO.builder()
                .id(f.getId()).category(f.getCategory()).question(f.getQuestion())
                .answer(f.getAnswer()).viewCount(f.getViewCount())
                .build();
    }
}
