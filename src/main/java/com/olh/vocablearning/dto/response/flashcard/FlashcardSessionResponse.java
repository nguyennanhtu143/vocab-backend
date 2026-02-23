package com.olh.vocablearning.dto.response.flashcard;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.flashcard.FlashcardSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class FlashcardSessionResponse {
  private Integer id;
  private Integer userId;
  private Integer deckId;
  private Integer cardsStudied;
  private Integer cardsCorrect;
  private Integer estimatedTimeMinutes;
  private Boolean isPaused;
  private Long pausedAt;
  private Long startTime;
  private Long endTime;
  private FlashcardSession.SessionStatus status;
} 