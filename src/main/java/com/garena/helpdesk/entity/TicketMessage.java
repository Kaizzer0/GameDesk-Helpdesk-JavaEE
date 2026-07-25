package com.garena.helpdesk.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

/**
 * Luong hoi thoai giua User va Staff tren 1 ticket.
 * Bang nay KHONG co trong tai lieu thiet ke goc du UI (khung chat) va Actor description
 * da mo ta ro "Trao doi voi nhan vien ho tro" - day la mot khoang thieu quan trong da duoc bo sung.
 */
@Entity
@Table(name = "ticket_messages", indexes = @Index(name = "idx_msg_ticket", columnList = "ticket_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TicketMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    /** Snapshot vai tro tai thoi diem gui (phong khi role cua sender thay doi sau nay). */
    @Enumerated(EnumType.STRING)
    @Column(name = "sender_role", nullable = false, length = 20)
    private Role senderRole;

    @Lob
    @Column(nullable = false)
    private String message;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
