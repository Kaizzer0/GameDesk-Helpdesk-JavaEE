package com.garena.helpdesk.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

/** Chuan hoa truong "type" cua Ticket (thay vi hardcode chuoi) - dieu khien routing cho . */
@Entity
@Table(name = "ticket_categories", uniqueConstraints = @UniqueConstraint(name = "uk_category_code", columnNames = "code"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TicketCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "default_priority", nullable = false, length = 20)
    private Priority defaultPriority;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_queue", nullable = false, length = 20)
    private TargetQueue targetQueue;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
