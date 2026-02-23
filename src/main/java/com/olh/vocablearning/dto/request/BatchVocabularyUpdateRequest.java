package com.olh.vocablearning.dto.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.dto.antonym.AntonymDTO;
import com.olh.vocablearning.dto.commonstructure.CommonStructureDTO;
import com.olh.vocablearning.dto.example.ExampleDTO;
import com.olh.vocablearning.dto.relateword.RelatedWordDTO;
import com.olh.vocablearning.dto.synonym.SynonymDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class BatchVocabularyUpdateRequest {
  private List<VocabularyUpdateItem> items;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public static class VocabularyUpdateItem {
    private Integer vocabularyId;
    private List<ExampleDTO> examples;
    private List<SynonymDTO> synonyms;
    private List<AntonymDTO> antonyms;
    private List<RelatedWordDTO> relatedWords;
    private List<CommonStructureDTO> commonStructures;
  }
}
