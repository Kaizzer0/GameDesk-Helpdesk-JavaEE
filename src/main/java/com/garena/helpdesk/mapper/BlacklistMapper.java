package com.garena.helpdesk.mapper;

import com.garena.helpdesk.dto.BlacklistDTO;
import com.garena.helpdesk.entity.Blacklist;

public final class BlacklistMapper {

    private BlacklistMapper() {}

    public static BlacklistDTO toDto(Blacklist b) {
        return BlacklistDTO.builder()
                .id(b.getId()).identifier(b.getIdentifier()).type(b.getType().name())
                .reason(b.getReason()).expiresAt(b.getExpiresAt())
                .createdByName(b.getCreatedBy() != null ? b.getCreatedBy().getFullName() : null)
                .createdAt(b.getCreatedAt())
                .build();
    }
}
