package com.olh.vocablearning.dto.request.mocktest;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class SubmitMockTestRequest {
    @NotNull(message = "Test session ID is required")
    private Integer testSessionId;
    
    @NotNull(message = "Answers are required")
    @Size(min = 1, message = "At least one answer is required")
    @Valid
    private List<TestAnswerRequest> answers;
    
    @NotNull(message = "Total time is required")
    @Positive(message = "Total time must be positive")
    private Long totalTimeSeconds;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class TestAnswerRequest {
        @NotNull(message = "Question ID is required")
        private Integer questionId;
        
        private Integer answerId; // For multiple choice questions
        private String userAnswer; // For fill-in-blank and word ordering
        
        @Positive(message = "Answer time must be positive")
        private Integer answerTimeSeconds;
    }
} 