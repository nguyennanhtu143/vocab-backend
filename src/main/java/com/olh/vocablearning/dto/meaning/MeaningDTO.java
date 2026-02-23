package com.olh.vocablearning.dto.meaning;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.dto.wordtype.WordTypeDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MeaningDTO {
  private Integer id;
  private WordTypeDTO wordType;
  private String meaningEnglish;
  private String meaningVietnamese;
  private Integer vocabularyId;
}
