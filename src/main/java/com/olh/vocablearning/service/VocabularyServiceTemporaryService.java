package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.BatchVocabularyUpdateRequest;
import com.olh.vocablearning.entity.vocabulary.*;
import com.olh.vocablearning.exception.base.NotFoundException;
import com.olh.vocablearning.repository.vocabulary.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VocabularyServiceTemporaryService {
  private final VocabularyRepository vocabularyRepository;
  private final ExampleRepository exampleRepository;
  private final SynonymRepository synonymRepository;
  private final AntonymRepository antonymRepository;
  private final RelatedWordRepository relatedWordRepository;
  private final CommonStructureRepository commonStructureRepository;


  @Transactional
  public void batchUpdateVocabularyDetails(BatchVocabularyUpdateRequest batchRequest) {
    if (batchRequest.getItems() == null || batchRequest.getItems().isEmpty()) {
      return;
    }

    // Collect all vocabulary IDs
    Set<Integer> vocabularyIds = batchRequest.getItems().stream()
          .map(BatchVocabularyUpdateRequest.VocabularyUpdateItem::getVocabularyId)
          .collect(Collectors.toSet());

    // Check if all vocabularies exist
    Map<Integer, Vocabulary> vocabularyMap = vocabularyRepository.findAllById(vocabularyIds).stream()
          .collect(Collectors.toMap(Vocabulary::getId, v -> v));

    // Check for missing vocabularies
    List<Integer> missingIds = vocabularyIds.stream()
          .filter(id -> !vocabularyMap.containsKey(id))
          .collect(Collectors.toList());

    if (!missingIds.isEmpty()) {
      throw new NotFoundException("Vocabularies not found with ids: " + missingIds);
    }

    // Process each item in the batch
    List<Example> allExamples = new ArrayList<>();
    List<Synonym> allSynonyms = new ArrayList<>();
    List<Antonym> allAntonyms = new ArrayList<>();
    List<RelatedWord> allRelatedWords = new ArrayList<>();
    List<CommonStructure> allCommonStructures = new ArrayList<>();

    for (BatchVocabularyUpdateRequest.VocabularyUpdateItem item : batchRequest.getItems()) {
      Integer vocabularyId = item.getVocabularyId();

      // Collect examples
      if (item.getExamples() != null && !item.getExamples().isEmpty()) {
        List<Example> examples = item.getExamples().stream()
              .map(dto -> {
                Example example = new Example();
                example.setVocabularyId(vocabularyId);
                example.setExampleEnglish(dto.getExampleEnglish());
                example.setExampleVietnamese(dto.getExampleVietnamese());
                example.setAudioUrl(dto.getAudioUrl());
                return example;
              })
              .collect(Collectors.toList());
        allExamples.addAll(examples);
      }

      // Collect synonyms
      if (item.getSynonyms() != null && !item.getSynonyms().isEmpty()) {
        List<Synonym> synonyms = item.getSynonyms().stream()
              .map(dto -> {
                Synonym synonym = new Synonym();
                synonym.setVocabularyId(vocabularyId);
                synonym.setSynonym(dto.getSynonym());
                return synonym;
              })
              .collect(Collectors.toList());
        allSynonyms.addAll(synonyms);
      }

      // Collect antonyms
      if (item.getAntonyms() != null && !item.getAntonyms().isEmpty()) {
        List<Antonym> antonyms = item.getAntonyms().stream()
              .map(dto -> {
                Antonym antonym = new Antonym();
                antonym.setVocabularyId(vocabularyId);
                antonym.setAntonym(dto.getAntonym());
                return antonym;
              })
              .collect(Collectors.toList());
        allAntonyms.addAll(antonyms);
      }

      // Collect related words
      if (item.getRelatedWords() != null && !item.getRelatedWords().isEmpty()) {
        List<RelatedWord> relatedWords = item.getRelatedWords().stream()
              .map(dto -> {
                RelatedWord relatedWord = new RelatedWord();
                relatedWord.setVocabularyId(vocabularyId);
                relatedWord.setRelatedWord(dto.getRelatedWord());
                return relatedWord;
              })
              .collect(Collectors.toList());
        allRelatedWords.addAll(relatedWords);
      }

      // Collect common structures
      if (item.getCommonStructures() != null && !item.getCommonStructures().isEmpty()) {
        List<CommonStructure> commonStructures = item.getCommonStructures().stream()
              .map(dto -> {
                CommonStructure commonStructure = new CommonStructure();
                commonStructure.setVocabularyId(vocabularyId);
                commonStructure.setStructureEnglish(dto.getStructureEnglish());
                commonStructure.setStructureVietnamese(dto.getStructureVietnamese());
                return commonStructure;
              })
              .collect(Collectors.toList());
        allCommonStructures.addAll(commonStructures);
      }
    }

    // Save all collected entities in batch
    if (!allExamples.isEmpty()) {
      exampleRepository.saveAll(allExamples);
    }

    if (!allSynonyms.isEmpty()) {
      synonymRepository.saveAll(allSynonyms);
    }

    if (!allAntonyms.isEmpty()) {
      antonymRepository.saveAll(allAntonyms);
    }

    if (!allRelatedWords.isEmpty()) {
      relatedWordRepository.saveAll(allRelatedWords);
    }

    if (!allCommonStructures.isEmpty()) {
      commonStructureRepository.saveAll(allCommonStructures);
    }
  }
}
