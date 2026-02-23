package com.olh.vocablearning.dto.request.exercise;

import lombok.Data;
import java.util.List;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ExerciseSubmitRequest {
    private List<UserAnswerRequest> answers;
    
    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class UserAnswerRequest {
        private Integer userAnswerId;
        private Integer questionId;
        private Integer answerId;
        private String userAnswer;
    }
} 