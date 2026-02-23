package com.olh.vocablearning.dto.response.exercise;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AnswerProgressResponse {
    private Integer exerciseId;
    private Integer exerciseResultId;
    private List<UserAnswerDTO> answers;

    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class UserAnswerDTO {
        private Integer questionId;
        private Integer answerId;
        private String userAnswer;
        private Integer userAnswerId;
    }
} 