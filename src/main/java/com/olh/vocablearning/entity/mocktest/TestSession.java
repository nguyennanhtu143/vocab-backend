package com.olh.vocablearning.entity.mocktest;

import com.olh.vocablearning.constants.DifficultEnum;
import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_sessions", indexes = {
    @Index(name = "idx_test_sessions_user_id", columnList = "user_id"),
    @Index(name = "idx_test_sessions_start_time", columnList = "start_time"),
    @Index(name = "idx_test_sessions_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestSession extends BaseEntityWithUpdater<Integer> {
    @Column(name = "user_id", nullable = false)
    private Integer userId;
    
    @Column(name = "selected_difficulty", nullable = false)
    @Convert(converter = DifficultEnum.Converter.class)
    private DifficultEnum selectedDifficulty;
    
    @Column(name = "total_questions", nullable = false)
    private Integer totalQuestions;
    
    @Column(name = "questions_selected", nullable = false, columnDefinition = "TEXT")
    private String questionsSelected; // JSON array of question IDs
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.IN_PROGRESS;
    
    public enum Status {
        IN_PROGRESS, COMPLETED, ABANDONED
    }
} 