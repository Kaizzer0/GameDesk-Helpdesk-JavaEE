package com.garena.helpdesk.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BlacklistDTO {
    private Long id;
    private String identifier;
    private String type;
    private String reason;
    private LocalDateTime expiresAt;
    private String createdByName;
    private LocalDateTime createdAt;
}
