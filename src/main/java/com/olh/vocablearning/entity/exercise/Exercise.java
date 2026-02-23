package com.olh.vocablearning.entity.exercise;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercises")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
public class Exercise extends BaseEntityWithUpdater<Long> {
    private String title;
    private String description;
    
    @Column(name = "topic_id")
    private Integer topicId;
    
    @Column(name = "level_id")
    private Integer levelId;
    
    @Column(name = "exercise_type_id")
    private Integer exerciseTypeId;
    
    @Column(name = "time_limit")
    private Integer timeLimit;
    
    @Column(name = "total_questions")
    private Integer totalQuestions;
    
    @Column(name = "passing_score")
    private Integer  passingScore;
    
    @Column(name = "is_active")
    private Boolean isActive;
} 