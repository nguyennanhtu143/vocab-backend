package com.olh.vocablearning.dto.request.flashcard;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.flashcard.FlashcardSettings.CardFaceOrder;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CreateFlashcardSettingsRequest {
  private Integer userId;

  @Min(1)
  private Integer cardsPerSession;

  private CardFaceOrder cardFaceOrder;

  private Boolean autoAudio;

  private Boolean showExamples;
} 