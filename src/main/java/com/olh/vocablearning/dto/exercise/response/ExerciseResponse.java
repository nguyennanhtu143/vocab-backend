package com.olh.vocablearning.dto.exercise.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@AllArgsConstructor(staticName = "of")
public class ExerciseResponse {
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
    private Long createdAt;
    private Long lastUpdatedAt;
    private Long createdBy;
    private Long lastUpdatedBy;
    private List<QuestionResponse> questions;
    private Integer attempts;
    private Double averageScore;
} 