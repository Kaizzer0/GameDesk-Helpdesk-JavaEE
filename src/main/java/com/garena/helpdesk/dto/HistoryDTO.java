package com.garena.helpdesk.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HistoryDTO {
    private String actorName;
    private String action;
    private String oldValue;
    private String newValue;
    private String reason;
    private LocalDateTime createdAt;
}
