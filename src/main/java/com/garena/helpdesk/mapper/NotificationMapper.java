package com.garena.helpdesk.mapper;

import com.garena.helpdesk.dto.NotificationDTO;
import com.garena.helpdesk.entity.Notification;

public final class NotificationMapper {

    private NotificationMapper() {}

    public static NotificationDTO toDto(Notification n) {
        return NotificationDTO.builder()
                .id(n.getId())
                .title(n.getTitle())
                .body(n.getBody())
                .type(n.getType().name())
                .isRead(n.getIsRead())
                .ticketId(n.getTicket() != null ? n.getTicket().getId() : null)
                .createdAt(n.getCreatedAt())
                .build();
    }
}
