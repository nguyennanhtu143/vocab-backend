package com.olh.vocablearning.dto.exercise.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@AllArgsConstructor(staticName = "of")
public class AnswerResponse {
    private Integer id;
    private Integer questionId;
    private String answerText;
    private Boolean isCorrect;
    private String explanation;
    private Integer orderIndex;
    private Long createdAt;
} 