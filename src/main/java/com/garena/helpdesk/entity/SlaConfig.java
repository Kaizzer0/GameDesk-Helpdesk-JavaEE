package com.garena.helpdesk.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

/** UC-17: Admin cau hinh SLA theo tung muc uu tien (gio phan hoi). Khop voi hanh vi thuc te cua prototype. */
@Entity
@Table(name = "sla_configs", uniqueConstraints = @UniqueConstraint(name = "uk_sla_priority", columnNames = "priority"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SlaConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority;

    @Column(name = "response_hours", nullable = false)
    private Integer responseHours;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
