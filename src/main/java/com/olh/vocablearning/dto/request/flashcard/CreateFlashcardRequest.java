package com.olh.vocablearning.dto.request.flashcard;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateFlashcardRequest {
  private Integer deckId;

  @NotBlank(message = "Front content is required")
  private String frontContent;

  @NotBlank(message = "Back content is required")
  private String backContent;

  private String imageUrl;
  private String audioUrl;
  private String example;
  private Integer orderIndex;
  private String note;
} 