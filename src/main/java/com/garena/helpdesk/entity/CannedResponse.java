package com.garena.helpdesk.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "canned_responses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CannedResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50)
    private String shortcut;

    @Column(nullable = false, length = 150)
    private String title;

    /** Ho tro placeholder dang {tenNguoiDung}, {maTicket}, {game}, {loaiLoi}, {tenNhanVien}, {trangThai} */
    @Lob
    @Column(name = "body_template", nullable = false)
    private String bodyTemplate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
