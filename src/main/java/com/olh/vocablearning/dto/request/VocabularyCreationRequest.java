package com.olh.vocablearning.dto.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.dto.antonym.AntonymDTO;
import com.olh.vocablearning.dto.commonstructure.CommonStructureDTO;
import com.olh.vocablearning.dto.example.ExampleDTO;
import com.olh.vocablearning.dto.meaning.MeaningDTO;
import com.olh.vocablearning.dto.relateword.RelatedWordDTO;
import com.olh.vocablearning.dto.synonym.SynonymDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class VocabularyCreationRequest {
  private Integer id;
  private String word;
  private String pronunciation;
  private String imageUrl;
  private String audioUrl;
  private String notes;
  private String publicNotes;
  private Integer topicId;
  private Integer levelId;
  private String toeicScoreRange;
  private String status;

  private List<MeaningDTO> meanings;
  private List<ExampleDTO> examples;
  private List<SynonymDTO> synonyms;
  private List<AntonymDTO> antonyms;
  private List<RelatedWordDTO> relatedWords;
  private List<CommonStructureDTO> commonStructures;
}
