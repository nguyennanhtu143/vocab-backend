package com.olh.vocablearning.entity.exercise;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_answers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
    public class UserAnswer extends BaseEntityWithUpdater<Integer> {
    @Column(name = "exercise_result_id")
    private Integer exerciseResultId;
    
    @Column(name = "question_id")
    private Integer questionId;
    
    @Column(name = "answer_id")
    private Integer answerId;
    
    @Column(name = "user_answer")
    private String userAnswer;
    
    @Column(name = "is_correct")
    private Boolean isCorrect;
} 