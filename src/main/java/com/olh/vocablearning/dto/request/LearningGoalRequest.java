package com.olh.vocablearning.dto.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.LearningGoal.GoalType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.Date;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class LearningGoalRequest {

    @NotNull(message = "Goal type cannot be null")
    private GoalType goalType;

    @NotNull(message = "Target value cannot be null")
    @Positive(message = "Target value must be positive")
    private Integer targetValue;

    @NotNull(message = "Start date cannot be null")
    private Date startDate;

    @NotNull(message = "End date cannot be null")
    // Consider adding validation to ensure end date is after start date if needed
    private Date endDate;
} 