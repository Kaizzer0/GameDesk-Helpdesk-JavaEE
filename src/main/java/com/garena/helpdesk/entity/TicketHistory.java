package com.garena.helpdesk.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

/**
 * Audit log dung chung (UC-11, UC-18, UC-19). ticket co the NULL cho cac su kien he thong
 * khong gan voi ticket cu the (vi du: Admin doi cau hinh SLA).
 */
@Entity
@Table(name = "ticket_history", indexes = @Index(name = "idx_history_ticket", columnList = "ticket_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TicketHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    /** Ten hien thi cua actor tai thoi diem ghi log - fallback khi actor la "System" (khong co User row). */
    @Column(name = "actor_name_snapshot", nullable = false, length = 100)
    private String actorNameSnapshot;

    @Column(nullable = false, length = 150)
    private String action;

    @Column(name = "old_value", length = 255)
    private String oldValue;

    @Column(name = "new_value", length = 255)
    private String newValue;

    @Column(length = 255)
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
