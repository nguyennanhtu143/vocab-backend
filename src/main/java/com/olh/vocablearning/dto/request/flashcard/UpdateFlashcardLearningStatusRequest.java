package com.olh.vocablearning.dto.request.flashcard;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.flashcard.FlashcardLearningHistory.LearningStatus;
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
public class UpdateFlashcardLearningStatusRequest {
  @NotNull(message = "User ID is required")
  private Integer userId;

  @NotNull(message = "Flashcard ID is required")
  private Integer flashcardId;

  @NotNull(message = "Status is required")
  private LearningStatus status;
} 