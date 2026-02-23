package com.olh.vocablearning.entity;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "learning_goals")
public class LearningGoal extends BaseEntityWithUpdater<Long> {

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false, length = 50)
    private GoalType goalType;

    @Column(name = "target_value", nullable = false)
    private Integer targetValue;

    @Column(name = "start_date", nullable = false)
    private Long startDate;

    @Column(name = "end_date", nullable = false)
    private Long endDate;

    // Enum for GoalType - based on the image description
    public enum GoalType {
        DAILY_WORDS,        // Số từ mỗi ngày
        DAILY_FLASHCARDS,   // Số flashcard mỗi ngày
        WEEKLY_EXERCISES,   // Số bài tập mỗi tuần
        TOEIC_SCORE         // Điểm TOEIC mục tiêu
    }
} 