package com.garena.helpdesk.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TicketListItemDTO {
    private Long id;
    private String ticketCode;
    private String title;
    private String gameName;
    private String categoryName;
    private String status;
    private String priority;
    private Integer escalationLevel;
    private String staffName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime slaDeadline;
    private Boolean locked;
}
