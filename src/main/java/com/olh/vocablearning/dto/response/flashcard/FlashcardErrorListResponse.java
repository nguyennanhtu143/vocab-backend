package com.olh.vocablearning.dto.response.flashcard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlashcardErrorListResponse {
  private Integer id;
  private Integer userId;
  private Integer sessionId;
  private Integer flashcardId;
  private Integer deckId;
  private Integer errorCount;
  private Long lastErrorTime;
  private Integer answerTime;
  private Boolean isMastered;
  private Long nextReviewTime;
  private Integer reviewIntervalDays;
  private Double difficultyFactor;
  private Boolean isActive;
  private Long createdAt;
  private Long lastUpdatedAt;
}

