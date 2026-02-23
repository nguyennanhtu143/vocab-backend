package com.olh.vocablearning.dto.relateword;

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
public class RelatedWordDTO {
  private Integer id;
  private String relatedWord;
  private Integer vocabularyId;
  private Integer createdBy;
  private Long createdAt;
}
