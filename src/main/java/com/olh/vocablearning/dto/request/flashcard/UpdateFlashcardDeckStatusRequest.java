package com.olh.vocablearning.dto.request.flashcard;

import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateFlashcardDeckStatusRequest {
  @NotNull(message = "Status is required")
  private FlashcardDeck.FlashcardDeckStatus status;
}