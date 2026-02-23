package com.olh.vocablearning.entity.roadmap;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_roadmap_lessons")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRoadmapLesson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "lesson_id", nullable = false)
    private Long lessonId;

    @Column(name = "roadmap_id", nullable = false)
    private Long roadmapId;

    @Column(name = "status")
    private Byte status;

    @Column(name = "best_test_score")
    private Integer bestTestScore;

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