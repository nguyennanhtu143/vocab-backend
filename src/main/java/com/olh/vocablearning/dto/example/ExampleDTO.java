package com.olh.vocablearning.dto.example;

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
public class ExampleDTO {
  private Integer id;
  private String exampleEnglish;
  private String exampleVietnamese;
  private String audioUrl;
  private Integer vocabularyId;
}
