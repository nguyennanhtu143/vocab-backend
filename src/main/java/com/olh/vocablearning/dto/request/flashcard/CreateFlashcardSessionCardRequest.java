package com.olh.vocablearning.dto.request.flashcard;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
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
public class CreateFlashcardSessionCardRequest {
  @NotNull(message = "Session ID is required")
  private Integer sessionId;

  @NotNull(message = "Flashcard ID is required")
  private Integer flashcardId;

  @NotNull(message = "Is correct is required")
  private Boolean isCorrect;

  @NotNull(message = "Answer time is required")
  private Integer answerTime;
} 