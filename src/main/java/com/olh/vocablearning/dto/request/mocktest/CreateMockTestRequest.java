package com.olh.vocablearning.dto.request.mocktest;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.constants.DifficultEnum;
import com.olh.vocablearning.validation.ValidEnum;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CreateMockTestRequest {
    @NotNull(message = "Difficulty is required")
    @ValidEnum(enumClass = DifficultEnum.class, message = "Difficulty must be one of: EASY, MEDIUM, HARD")
    private DifficultEnum difficulty;
} 