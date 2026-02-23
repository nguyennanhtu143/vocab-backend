package com.olh.vocablearning.dto.exercise.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@AllArgsConstructor(staticName = "of")
public class ExerciseStatisticsResponse {
    private Long totalExercises;
    private Long totalUsers;
    private Double averageScore;
    private Double completionRate;
} 