package com.garena.helpdesk.dto;

import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class TicketCreateRequest {
    @NotNull private Long gameId;
    @NotNull private Long categoryId;
    @NotBlank private String title;
    @NotBlank private String description;
    private List<String> attachmentUrls;
    private Boolean refundRequested;
    private java.math.BigDecimal refundAmount;
    private String refundPaymentMethod;
    private String refundBankAccount;
}
