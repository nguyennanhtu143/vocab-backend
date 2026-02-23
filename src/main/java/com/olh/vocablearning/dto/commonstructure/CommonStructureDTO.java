package com.olh.vocablearning.dto.commonstructure;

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
public class CommonStructureDTO {
  private Integer id;
  private String structureEnglish;
  private String structureVietnamese;
  private Integer vocabularyId;

  public CommonStructureDTO(Integer id, String structureEnglish, String structureVietnamese) {
    this.id = id;
    this.structureEnglish = structureEnglish;
    this.structureVietnamese = structureVietnamese;
  }
}
