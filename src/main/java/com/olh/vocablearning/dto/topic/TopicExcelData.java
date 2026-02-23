package com.olh.vocablearning.dto.topic;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.dto.vocabulary.VocabularyExcelData;
import com.olh.vocablearning.entity.topic.Topic;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TopicExcelData {
  private Topic topic;
  private List<VocabularyExcelData> vocabularies = new ArrayList<>();
}
