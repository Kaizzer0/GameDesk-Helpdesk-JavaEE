package com.garena.helpdesk.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

/**
 * Danh dau 1 ticket la "ticket goc" (master) cua mot su co gop .
 * Cac ticket con tro ve master thong qua Ticket.mergedIntoTicket (khong dung mang childTicketIds[]).
 */
@Entity
@Table(name = "incident_tickets", uniqueConstraints = @UniqueConstraint(name = "uk_incident_master", columnNames = "master_ticket_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IncidentTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "master_ticket_id", nullable = false)
    private Ticket masterTicket;

    @Lob
    private String resolution;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
