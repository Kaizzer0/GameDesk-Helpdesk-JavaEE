package com.garena.helpdesk.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WalletTransactionDTO {
    private Long id;
    private BigDecimal amount;
    private String type;
    private String ticketCode;
    private LocalDateTime createdAt;
}
