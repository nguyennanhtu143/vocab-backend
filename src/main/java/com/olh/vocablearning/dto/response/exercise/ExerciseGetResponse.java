package com.olh.vocablearning.dto.response.exercise;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ExerciseGetResponse {
    private Long id;
    private String title;
    private String description;
    private Integer topicId;
    private Integer levelId;
    private Integer exerciseTypeId;
    private Integer timeLimit;
    private Integer totalQuestions;
    private Integer passingScore;
    private Boolean isActive;
    private List<QuestionResponse> questions;
    
    @Data
    public static class QuestionResponse {
        private Integer id;
        private String questionText;
        private String questionType;
        private List<AnswerResponse> answers;
    }
    
    @Data
    public static class AnswerResponse {
        private Integer id;
        private String answerText;
        private Integer orderIndex;
    }
} 