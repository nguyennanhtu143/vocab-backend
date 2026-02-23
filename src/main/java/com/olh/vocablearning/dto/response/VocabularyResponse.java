package com.olh.vocablearning.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.dto.commonstructure.CommonStructureDTO;
import com.olh.vocablearning.dto.example.ExampleDTO;
import com.olh.vocablearning.dto.level.LevelDTO;
import com.olh.vocablearning.dto.meaning.MeaningDTO;
import com.olh.vocablearning.dto.topic.TopicDTO;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VocabularyResponse {
  private Integer id;
  private String word;
  private String pronunciation;
  private String imageUrl;
  private String audioUrl;
  private String notes;
  private String publicNotes;
  private String toeicScoreRange;
  private String status;
  private Boolean isFavorite;
  private String userNote;
  private TopicDTO topic;
  private LevelDTO level;

  private List<MeaningDTO> meanings = new ArrayList<>();
  private List<ExampleDTO> examples = new ArrayList<>();
  private List<CommonStructureDTO> commonStructures = new ArrayList<>();
  private List<String> synonyms = new ArrayList<>();
  private List<String> antonyms = new ArrayList<>();
  private List<String> relatedWords = new ArrayList<>();

  public VocabularyResponse(
        Integer id, String word, String pronunciation, String imageUrl,
        String audioUrl, String notes, String publicNotes,
        String toeicScoreRange, Vocabulary.VocabularyStatus status,
        Boolean isFavorite, String userNote,
        TopicDTO topic, LevelDTO level
  ) {
    this.id = id;
    this.word = word;
    this.pronunciation = pronunciation;
    this.imageUrl = imageUrl;
    this.audioUrl = audioUrl;
    this.notes = notes;
    this.publicNotes = publicNotes;
    this.toeicScoreRange = toeicScoreRange;
    this.status = status.name();
    this.topic = topic;
    this.level = level;
  }
}
