package com.olh.vocablearning.dto.exercise.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ExerciseFilterRequest {
    private Integer topicId;
    private Integer levelId;
    private Integer exerciseTypeId;
    private Boolean isActive;
    private String searchText;
    private Integer page = 0;
    private Integer size = 10;
} 