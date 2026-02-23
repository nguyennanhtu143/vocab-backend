package com.olh.vocablearning.dto.request.flashcard;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckFlashcardDeckNameRequest {
  @NotBlank(message = "Name is required")
  private String name;
} 