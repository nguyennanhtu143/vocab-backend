package com.olh.vocablearning.dto.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.LearningGoal;
import com.olh.vocablearning.entity.LearningGoal.GoalType;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class LearningGoalResponse {
    private Long id;
    private GoalType goalType;
    private Integer targetValue;
    private Long startDate;
    private Long endDate;
    private Long createdAt;
    private Long lastUpdatedAt;
    private Long createdBy;
    private Long lastUpdatedBy;

    public static LearningGoalResponse from(LearningGoal entity) {
        LearningGoalResponse response = new LearningGoalResponse();
        response.setId(entity.getId());
        response.setGoalType(entity.getGoalType());
        response.setTargetValue(entity.getTargetValue());
        response.setStartDate(entity.getStartDate());
        response.setEndDate(entity.getEndDate());
        response.setCreatedAt(entity.getCreatedAt());
        response.setLastUpdatedAt(entity.getLastUpdatedAt());
        response.setCreatedBy(entity.getCreatedBy());
        response.setLastUpdatedBy(entity.getLastUpdatedBy());
        return response;
    }
} 