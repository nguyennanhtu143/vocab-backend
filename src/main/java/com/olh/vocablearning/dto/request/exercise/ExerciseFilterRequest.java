package com.olh.vocablearning.dto.request.exercise;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.NoArgsConstructor;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Builder
public class ExerciseFilterRequest {
    private Integer topicId;
    private Integer levelId;
    private String title;
    private Integer exerciseTypeId;
    private Boolean isActive = true;
    private String searchKeyword;
} 