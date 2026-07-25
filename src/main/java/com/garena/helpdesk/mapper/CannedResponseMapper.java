package com.garena.helpdesk.mapper;

import com.garena.helpdesk.dto.CannedResponseDTO;
import com.garena.helpdesk.entity.CannedResponse;

public final class CannedResponseMapper {

    private CannedResponseMapper() {}

    public static CannedResponseDTO toDto(CannedResponse c) {
        return CannedResponseDTO.builder()
                .id(c.getId()).shortcut(c.getShortcut()).title(c.getTitle()).bodyTemplate(c.getBodyTemplate())
                .build();
    }
}
