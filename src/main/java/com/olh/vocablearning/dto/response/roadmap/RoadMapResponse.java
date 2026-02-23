package com.olh.vocablearning.dto.response.roadmap;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class RoadMapResponse {
    private Long id;
    private String title;
    private String description;
    private Byte difficultyLevel;
    private Integer totalWords;
    private Integer estimatedDurationDays;
    private Byte category;
    private Boolean isFeatured;

    // Getters and setters
} 