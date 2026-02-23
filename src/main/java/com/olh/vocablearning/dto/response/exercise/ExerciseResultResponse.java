package com.olh.vocablearning.dto.response.exercise;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ExerciseResultResponse {
    private Integer resultId;
    private Integer exerciseId;
    private Integer userId;
    private Integer score;
    private Integer duration;
    private String  completionStatus;
    private List<UserAnswerResponse> answers;
    
    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class UserAnswerResponse {
        private Integer questionId;
        private Integer answerId;
        private String userAnswer;
        private Boolean isCorrect;
        private String explanation;
    }
} 