package com.olh.vocablearning.entity.mocktest;

import com.olh.vocablearning.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "test_session_answers", indexes = {
    @Index(name = "idx_test_session_answers_session_id", columnList = "test_session_id"),
    @Index(name = "idx_test_session_answers_question_id", columnList = "question_id"),
    @Index(name = "idx_test_session_answers_is_correct", columnList = "is_correct")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestSessionAnswer extends BaseEntity<Integer> {
    
    @Column(name = "test_session_id", nullable = false)
    private Integer testSessionId;
    
    @Column(name = "question_id", nullable = false)
    private Integer questionId;
    
    @Column(name = "answer_id")
    private Integer answerId; // For multiple choice questions
    
    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer; // For fill-in-blank and word ordering
    
    @Column(name = "is_correct")
    private Boolean isCorrect;
    
    @Column(name = "answer_time")
    private Integer answerTime; // in seconds
    
    @Column(name = "question_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private QuestionType questionType;
    
    public enum QuestionType {
        MULTIPLE_CHOICE, FILL_IN_BLANK, WORD_ORDERING
    }
} 