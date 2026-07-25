package com.garena.helpdesk.mapper;

import com.garena.helpdesk.dto.HistoryDTO;
import com.garena.helpdesk.dto.MessageDTO;
import com.garena.helpdesk.dto.TicketDetailDTO;
import com.garena.helpdesk.dto.TicketListItemDTO;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.TicketAttachment;
import com.garena.helpdesk.entity.TicketHistory;
import com.garena.helpdesk.entity.TicketMessage;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public final class TicketMapper {

    private TicketMapper() {}

    public static TicketListItemDTO toListItem(Ticket t) {
        boolean locked = t.getLockedUntil() != null && t.getLockedUntil().isAfter(LocalDateTime.now());
        return TicketListItemDTO.builder()
                .id(t.getId())
                .ticketCode(t.getTicketCode())
                .title(t.getTitle())
                .gameName(t.getGame() != null ? t.getGame().getName() : null)
                .categoryName(t.getCategory() != null ? t.getCategory().getName() : null)
                .status(t.getStatus().name())
                .priority(t.getPriority().name())
                .escalationLevel(t.getEscalationLevel())
                .staffName(t.getStaff() != null ? t.getStaff().getFullName() : null)
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .slaDeadline(t.getSlaDeadline())
                .locked(locked)
                .build();
    }

    public static TicketDetailDTO toDetail(Ticket t, List<TicketAttachment> attachments,
                                            List<TicketMessage> messages, List<TicketHistory> history,
                                            Integer ratingScore) {
        boolean locked = t.getLockedUntil() != null && t.getLockedUntil().isAfter(LocalDateTime.now());
        return TicketDetailDTO.builder()
                .id(t.getId())
                .ticketCode(t.getTicketCode())
                .title(t.getTitle())
                .description(t.getDescription())
                .gameName(t.getGame() != null ? t.getGame().getName() : null)
                .categoryName(t.getCategory() != null ? t.getCategory().getName() : null)
                .status(t.getStatus().name())
                .priority(t.getPriority().name())
                .escalationLevel(t.getEscalationLevel())
                .userFullName(t.getUser() != null ? t.getUser().getFullName() : null)
                .staffName(t.getStaff() != null ? t.getStaff().getFullName() : null)
                .locked(locked)
                .lockedByName(locked && t.getLockedBy() != null ? t.getLockedBy().getFullName() : null)
                .lockedUntil(t.getLockedUntil())
                .createdAt(t.getCreatedAt())
                .slaDeadline(t.getSlaDeadline())
                .resolvedAt(t.getResolvedAt())
                .closedAt(t.getClosedAt())
                .refundRequested(t.getRefundRequested())
                .ratingScore(ratingScore)
                .attachmentUrls(attachments.stream().map(TicketAttachment::getFileUrl).collect(Collectors.toList()))
                .messages(messages.stream().map(TicketMapper::toMessageDto).collect(Collectors.toList()))
                .history(history.stream().map(TicketMapper::toHistoryDto).collect(Collectors.toList()))
                .build();
    }

    public static MessageDTO toMessageDto(TicketMessage m) {
        return MessageDTO.builder()
                .id(m.getId())
                .senderName(m.getSender().getFullName())
                .senderRole(m.getSenderRole().name())
                .message(m.getMessage())
                .createdAt(m.getCreatedAt())
                .build();
    }

    public static HistoryDTO toHistoryDto(TicketHistory h) {
        return HistoryDTO.builder()
                .actorName(h.getActorNameSnapshot())
                .action(h.getAction())
                .oldValue(h.getOldValue())
                .newValue(h.getNewValue())
                .reason(h.getReason())
                .createdAt(h.getCreatedAt())
                .build();
    }
}
