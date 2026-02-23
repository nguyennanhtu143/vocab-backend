package com.olh.vocablearning.dto.response.mocktest;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.constants.DifficultEnum;
import com.olh.vocablearning.dto.exercise.response.QuestionResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MockTestResponse {
    private Integer testSessionId;
    private DifficultEnum selectedDifficulty;
    private Integer totalQuestions;
    private List<QuestionResponse> questions;
    private LocalDateTime startTime;
    private Integer timeLimit; // in minutes
} 