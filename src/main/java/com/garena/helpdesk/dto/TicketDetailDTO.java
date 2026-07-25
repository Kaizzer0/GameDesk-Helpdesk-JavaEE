package com.garena.helpdesk.dto;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TicketDetailDTO {
    private Long id;
    private String ticketCode;
    private String title;
    private String description;
    private String gameName;
    private String categoryName;
    private String status;
    private String priority;
    private Integer escalationLevel;
    private String userFullName;
    private String staffName;
    private Boolean locked;
    private String lockedByName;
    private LocalDateTime lockedUntil;
    private LocalDateTime createdAt;
    private LocalDateTime slaDeadline;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private Boolean refundRequested;
    private Integer ratingScore;
    private List<String> attachmentUrls;
    private List<MessageDTO> messages;
    private List<HistoryDTO> history;
}
