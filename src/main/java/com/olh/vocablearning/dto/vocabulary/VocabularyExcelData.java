package com.olh.vocablearning.dto.vocabulary;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import com.olh.vocablearning.entity.vocabulary.VocabularyMeaning;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class VocabularyExcelData {
  private Vocabulary vocabulary;
  private List<VocabularyMeaning> meanings = new ArrayList<>();
}
