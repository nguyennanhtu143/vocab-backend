package com.olh.vocablearning.dto.response.progress;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ProgressResponse {
  private Long totalLearnedWords;
  private Long totalWords;
  private Long wordsLearnedToday;
  private Long totalCompletedDecks;
  private Double completedDecksPercentage;
  private Long totalStudyTimeThisMonth;
  private Long studyTimeToday;
} 