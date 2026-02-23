package com.olh.vocablearning.dto.exercise.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UpdateExerciseRequest {
    private String title;
    private String description;
    private Integer topicId;
    private Integer levelId;
    private Integer exerciseTypeId;
    private Integer timeLimit;
    private Integer totalQuestions;
    private Integer passingScore;
    private Boolean isActive;
    private List<UpdateQuestionRequest> questions;
    private List<Integer> existingQuestionIds;
} 