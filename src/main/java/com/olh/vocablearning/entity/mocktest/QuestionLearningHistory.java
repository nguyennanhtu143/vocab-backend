package com.olh.vocablearning.entity.mocktest;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "question_learning_history", 
       indexes = {
           @Index(name = "idx_question_learning_history_user_id", columnList = "user_id"),
           @Index(name = "idx_question_learning_history_question_id", columnList = "question_id"),
           @Index(name = "idx_question_learning_history_next_review_date", columnList = "next_review_date")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_user_question", columnNames = {"user_id", "question_id"})
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionLearningHistory extends BaseEntityWithUpdater<Integer> {
    
    @Column(name = "user_id", nullable = false)
    private Integer userId;
    
    @Column(name = "question_id", nullable = false)
    private Integer questionId;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private LearningStatus status = LearningStatus.UNKNOWN;
    
    @Column(name = "ease_factor", nullable = false)
    @Builder.Default
    private Float easeFactor = 2.5f;
    
    @Column(name = "interval_days", nullable = false)
    @Builder.Default
    private Integer interval = 1;
    
    @Column(name = "repetitions", nullable = false)
    @Builder.Default
    private Integer repetitions = 0;
    
    @Column(name = "next_review_date")
    private LocalDateTime nextReviewDate;
    
    @Column(name = "last_attempt_date")
    private LocalDateTime lastAttemptDate;
    
    public enum LearningStatus {
        KNOWN, UNKNOWN, REVIEWING
    }
} 