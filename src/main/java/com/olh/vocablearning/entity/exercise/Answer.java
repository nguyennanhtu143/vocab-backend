package com.olh.vocablearning.entity.exercise;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "answers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
public class Answer extends BaseEntityWithUpdater<Integer> {
    @Column(name = "question_id")
    private Integer questionId;
    
    @Column(name = "answer_text")
    private String answerText;
    
    @Column(name = "is_correct")
    private Boolean isCorrect;
    
    private String explanation;
    
    @Column(name = "order_index")
    private Integer orderIndex;
} 