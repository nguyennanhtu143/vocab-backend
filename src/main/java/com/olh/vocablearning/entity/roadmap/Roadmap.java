package com.olh.vocablearning.entity.roadmap;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "roadmaps")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Roadmap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "difficulty_level", nullable = false)
    private Byte difficultyLevel;

    @Column(name = "total_words", nullable = false)
    private Integer totalWords;

    @Column(name = "estimated_duration_days")
    private Integer estimatedDurationDays;

    @Column(nullable = false)
    private Byte category;

    @Column(name = "is_featured")
    private Boolean isFeatured;

    @Column(name = "is_active", nullable = false)
    private Byte isActive;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Getters and setters
} 