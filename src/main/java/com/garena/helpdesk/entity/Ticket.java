package com.garena.helpdesk.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tickets", uniqueConstraints = @UniqueConstraint(name = "uk_ticket_code", columnNames = "ticket_code"),
       indexes = {
           @Index(name = "idx_ticket_user", columnList = "user_id"),
           @Index(name = "idx_ticket_staff", columnList = "staff_id"),
           @Index(name = "idx_ticket_status", columnList = "status"),
           @Index(name = "idx_ticket_priority_status", columnList = "priority,status")
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ma hien thi dang TK-YYYYMMDD-NNN, sinh boi TicketCodeGenerator (khop voi prototype). */
    @Column(name = "ticket_code", nullable = false, length = 30)
    private String ticketCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private TicketCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id")
    private User staff;

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority;

    /** Cap do leo thang L1..L3 - doc lap voi priority (theo dung hanh vi cua prototype EscalationModal). */
    @Column(name = "escalation_level", nullable = false)
    @Builder.Default
    private Integer escalationLevel = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TicketStatus status = TicketStatus.NEW;

    @Column(name = "sla_deadline", nullable = false)
    private LocalDateTime slaDeadline;

 /** Singleton Bean lock: staff dang giu ticket + thoi diem het han khoa (15 phut). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locked_by")
    private User lockedBy;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

 /** Neu != null, ticket nay da bi gop vao ticket goc (master). Thay the cho mang childTicketIds[] (vi pham 1NF). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merged_into_ticket_id")
    private Ticket mergedIntoTicket;

    @Column(name = "refund_requested", nullable = false)
    @Builder.Default
    private Boolean refundRequested = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
