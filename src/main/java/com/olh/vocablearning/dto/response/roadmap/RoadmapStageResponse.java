package com.olh.vocablearning.dto.response.roadmap;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class RoadmapStageResponse {
    private Long id;
    private String title;
    private Long roadmapId;
    private Long userId;
    private String description;
    private Integer wordCount;
    private Integer passThreshold;
    private Integer learningStatus;
    private Long deckId;

    public RoadmapStageResponse(Long id, String title, Long roadmapId, Long userId,
        String description, Integer wordCount, Integer passThreshold, Integer learningStatus, Long deckId) {
        this.id = id;
        this.title = title;
        this.roadmapId = roadmapId;
        this.userId = userId;
        this.description = description;
        this.wordCount = wordCount;
        this.passThreshold = passThreshold;
        this.learningStatus = Objects.nonNull(learningStatus) ? learningStatus : 0;
        this.deckId = deckId;
    }
}