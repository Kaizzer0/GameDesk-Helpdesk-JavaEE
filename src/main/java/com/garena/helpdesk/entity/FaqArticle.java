package com.garena.helpdesk.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

/**
 * Thu vien FAQ tu-phuc-vu - man hinh nay DA co trong Figma UI (KnowledgeBase) va trong tai lieu
 * luong giao dien, nhung KHONG he co bang du lieu / BF / UC tuong ung trong tai lieu thiet ke goc.
 */
@Entity
@Table(name = "faq_articles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FaqArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false, length = 255)
    private String question;

    @Lob
    @Column(nullable = false)
    private String answer;

    @Column(name = "view_count", nullable = false)
    @Builder.Default
    private Integer viewCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
