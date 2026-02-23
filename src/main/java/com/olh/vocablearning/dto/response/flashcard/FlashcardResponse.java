package com.olh.vocablearning.dto.response.flashcard;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class FlashcardResponse {
  private Integer id;
  private Integer deckId;
  private String frontContent;
  private String backContent;
  private String imageUrl;
  private String audioUrl;
  private String example;
  private String note;
  private Integer orderIndex;
  private Boolean isActive;
}