package com.garena.helpdesk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CannedResponseDTO {
    private Long id;
    private String shortcut;
    private String title;
    private String bodyTemplate;
}
