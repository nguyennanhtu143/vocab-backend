package com.olh.vocablearning.dto.exercise.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UpdateAnswerRequest {
    private Integer id;
    private String answerText;
    private Boolean isCorrect;
    private String explanation;
    private Integer orderIndex;
} 