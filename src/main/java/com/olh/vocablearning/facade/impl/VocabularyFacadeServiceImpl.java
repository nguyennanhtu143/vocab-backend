package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.example.ExampleDTO;
import com.olh.vocablearning.dto.meaning.MeaningDTO;
import com.olh.vocablearning.dto.request.VocabularyCreationRequest;
import com.olh.vocablearning.dto.request.VocabularyFavoriteRequest;
import com.olh.vocablearning.dto.request.VocabularyFilterRequest;
import com.olh.vocablearning.dto.request.VocabularyNoteRequest;
import com.olh.vocablearning.dto.response.ImportVocabularyResponse;
import com.olh.vocablearning.dto.response.VocabularyFavoriteResponse;
import com.olh.vocablearning.dto.response.VocabularyNoteResponse;
import com.olh.vocablearning.dto.response.VocabularyResponse;
import com.olh.vocablearning.dto.topic.TopicExcelData;
import com.olh.vocablearning.dto.vocabulary.VocabularyExcelData;
import com.olh.vocablearning.dto.wordtype.WordTypeCache;
import com.olh.vocablearning.entity.topic.Topic;
import com.olh.vocablearning.entity.vocabulary.Antonym;
import com.olh.vocablearning.entity.vocabulary.CommonStructure;
import com.olh.vocablearning.entity.vocabulary.Example;
import com.olh.vocablearning.entity.vocabulary.RelatedWord;
import com.olh.vocablearning.entity.vocabulary.Synonym;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import com.olh.vocablearning.entity.vocabulary.VocabularyMeaning;
import com.olh.vocablearning.entity.vocabulary.VocabularyUserNote;
import com.olh.vocablearning.exception.VocabularyNotFoundException;
import com.olh.vocablearning.facade.VocabularyFacadeService;
import com.olh.vocablearning.helper.VocabularyExcelHelper;
import com.olh.vocablearning.service.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;
import static java.util.stream.Collectors.toMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class VocabularyFacadeServiceImpl implements VocabularyFacadeService {
  private final FavoriteVocabularyService favoriteVocabularyService;
  private final VocabularyService vocabularyService;
  private final VocabularyUserNoteService vocabularyUserNoteService;
  private final VocabularyMeaningService vocabularyMeaningService;
  private final ExampleService exampleService;
  private final CommonStructureService commonStructureService;
  private final SynonymService synonymService;
  private final AntonymService antonymService;
  private final RelatedWordService relatedWordService;
  private final VocabularyExcelHelper vocabularyExcelHelper;
  private final TopicService topicService;
  private final WordTypeService wordTypeService;

  @Override
  @Transactional
  public VocabularyFavoriteResponse toggleFavorite(VocabularyFavoriteRequest request) {
    log.info("(toggleFavorite) request: {}", request);

    Integer userId = getCurrentUserId();
    Vocabulary vocabulary = vocabularyService.findByIdOrThrowNotFoundException(request.getVocabularyId());
    boolean changed = false;
    boolean currentStatus;

    boolean isCurrentlyFavorite = favoriteVocabularyService.isFavoriteVocabulary(userId, request.getVocabularyId());

    if (Boolean.TRUE.equals(request.getIsFavorite()) && !isCurrentlyFavorite) {
      favoriteVocabularyService.addToFavorites(userId, request.getVocabularyId());
      changed = true;
      currentStatus = true;
    } else if (Boolean.TRUE.equals(!request.getIsFavorite()) && isCurrentlyFavorite) {
      favoriteVocabularyService.removeFromFavorites(userId, request.getVocabularyId());
      changed = true;
      currentStatus = false;
    } else {
      currentStatus = isCurrentlyFavorite;
    }

    log.info("(toggleFavorite) Kết quả thực hiện: đã thay đổi = {}, trạng thái hiện tại = {}",
          changed, currentStatus);

    return VocabularyFavoriteResponse.builder()
          .vocabularyId(vocabulary.getId())
          .word(vocabulary.getWord())
          .isFavorite(currentStatus)
          .changed(changed)
          .build();
  }

  @Override
  public VocabularyNoteResponse saveNote(VocabularyNoteRequest request) {
    log.info("(saveNote) request: {}", request);

    Vocabulary vocabulary = vocabularyService.findByIdOrThrowNotFoundException(request.getVocabularyId());
    Integer userId = getCurrentUserId();

    VocabularyUserNote savedNote = vocabularyUserNoteService.saveOrUpdateNote(userId, vocabulary.getId(), request.getNote());

    log.info("(saveNote) Đã lưu ghi chú thành công - noteId: {}", savedNote.getId());

    return VocabularyNoteResponse.builder()
          .vocabularyId(vocabulary.getId())
          .word(vocabulary.getWord())
          .note(savedNote.getNote())
          .noteId(savedNote.getId())
          .build();
  }

  @Override
  public VocabularyResponse get(Integer vocabularyId) {
    log.info("(get) vocabularyId: {}", vocabularyId);

    Long userId = Long.valueOf(getCurrentUserId());
    VocabularyResponse response = vocabularyService.get(vocabularyId, userId);

    response.setMeanings(vocabularyMeaningService.getVocabularyMeanings(vocabularyId));
    response.setExamples(exampleService.getVocabularyExamples(vocabularyId));
    response.setCommonStructures(commonStructureService.getVocabularyStructures(vocabularyId));
    response.setSynonyms(synonymService.getVocabularySynonyms(vocabularyId));
    response.setAntonyms(antonymService.getVocabularyAntonyms(vocabularyId));
    response.setRelatedWords(relatedWordService.getVocabularyRelatedWords(vocabularyId));

    return response;
  }

  @Override
  @Transactional
  public VocabularyResponse create(VocabularyCreationRequest request) {
    log.info("(create) request: {}", request);
    
    // Validate input
    validateVocabularyCreationRequest(request);
    
    // Create vocabulary entity and save
    Vocabulary vocabulary = createVocabularyFromRequest(request);
    vocabulary = vocabularyService.save(vocabulary);
    Integer vocabularyId = vocabulary.getId();
    
    // Process related entities
    processRelatedEntities(request, vocabularyId);
    
    // Tạo response từ entity đã lưu thay vì gọi hàm get
    return VocabularyResponse.builder()
          .id(vocabulary.getId())
          .word(vocabulary.getWord())
          .pronunciation(vocabulary.getPronunciation())
          .imageUrl(vocabulary.getImageUrl())
          .audioUrl(vocabulary.getAudioUrl())
          .notes(vocabulary.getNotes())
          .publicNotes(vocabulary.getPublicNotes())
          .toeicScoreRange(vocabulary.getToeicScoreRange())
          .status(vocabulary.getStatus().name())
          .build();
  }

  @Override
  @Transactional
  public VocabularyResponse update(VocabularyCreationRequest request) {
    log.info("(update) request: {}", request);
    
    if (request.getId() == null) {
      throw new IllegalArgumentException("Vocabulary ID must be provided for update operation");
    }
    
    // Validate vocabulary exists
    Vocabulary existingVocabulary = vocabularyService.findByIdOrThrowNotFoundException(request.getId());
    
    // Update vocabulary entity
    updateVocabularyFromRequest(existingVocabulary, request);
    existingVocabulary = vocabularyService.save(existingVocabulary);
    
    // Delete existing related entities and create new ones
    deleteRelatedEntities(request.getId());
    processRelatedEntities(request, request.getId());
    
    // Tạo response từ entity đã cập nhật thay vì gọi hàm get
    return VocabularyResponse.builder()
          .id(existingVocabulary.getId())
          .word(existingVocabulary.getWord())
          .pronunciation(existingVocabulary.getPronunciation())
          .imageUrl(existingVocabulary.getImageUrl())
          .audioUrl(existingVocabulary.getAudioUrl())
          .notes(existingVocabulary.getNotes())
          .publicNotes(existingVocabulary.getPublicNotes())
          .toeicScoreRange(existingVocabulary.getToeicScoreRange())
          .status(existingVocabulary.getStatus().name())
          .build();
  }

  @Override
  @Transactional
  public VocabularyResponse update(Integer id, VocabularyCreationRequest request) {
    log.info("(update) id: {}, request: {}", id, request);
    
    // Đảm bảo ID trong request là ID được truyền vào
    request.setId(id);
    
    return update(request);
  }

  @Override
  @Transactional
  public void delete(Integer vocabularyId) {
    log.info("(delete) vocabularyId: {}", vocabularyId);
    
    // Validate vocabulary exists
    vocabularyService.findByIdOrThrowNotFoundException(vocabularyId);
    
    // Delete all related entities
    deleteRelatedEntities(vocabularyId);
    
    // Delete vocabulary
    vocabularyService.delete(vocabularyId);
    
    log.info("(delete) Vocabulary deleted successfully: vocabularyId={}", vocabularyId);
  }

  @Override
  public PageResponse<VocabularyResponse> filter(VocabularyFilterRequest request) {
    log.info("(filter) request: {}", request);

    Integer userId = getCurrentUserId();
    request.setUserId(userId);
    PageResponse<VocabularyResponse> finalResponse;

    if (!StringUtils.hasText(request.getKeyword())) {
      finalResponse = vocabularyService.filter(request);
    } else {
      VocabularyFilterRequest exactRequest = cloneRequest(request);
      exactRequest.setExactMatch(true);

      PageResponse<VocabularyResponse> exactResults = vocabularyService.filter(exactRequest);

      if (!exactResults.getData().isEmpty() && exactResults.getSize() != 0) {
        log.info("Found exact matches for keyword: {}", request.getKeyword());
        finalResponse = exactResults;
      } else {
        log.info("Exact match returned no results. Using prefix match search for keyword: {}", request.getKeyword());
        VocabularyFilterRequest prefixRequest = cloneRequest(request);
        prefixRequest.setPrefixMatch(true);

        PageResponse<VocabularyResponse> prefixMatchResults = vocabularyService.filter(prefixRequest);

        if (!prefixMatchResults.getData().isEmpty() && prefixMatchResults.getSize() != 0) {
          log.info("Found prefix matches for keyword: {}", request.getKeyword());
          finalResponse = prefixMatchResults;
        } else {
          log.info("Prefix match returned no results. Using ngram match search for keyword: {}", request.getKeyword());
          VocabularyFilterRequest ngramRequest = cloneRequest(request);
          ngramRequest.setNgramMatch(true);

          finalResponse = vocabularyService.filter(ngramRequest);
        }
      }
    }

    if (!finalResponse.getData().isEmpty()) {
      List<Integer> vocabularyIds = finalResponse.getData().stream()
            .map(VocabularyResponse::getId)
            .toList();

      List<MeaningDTO> meanings = vocabularyMeaningService.getVocabularyMeanings(vocabularyIds);
      List<ExampleDTO> examples = exampleService.getVocabularyExamples(vocabularyIds);

      for (VocabularyResponse vocabulary : finalResponse.getData()) {
        Integer vocabId = vocabulary.getId();

        vocabulary.setMeanings(
              meanings.stream().filter(meaning -> meaning.getVocabularyId().equals(vocabId))
                    .toList()
        );

        vocabulary.setExamples(
              examples.stream()
                    .filter(example -> example.getVocabularyId().equals(vocabId))
                    .toList()
        );
      }
    }
    return finalResponse;
  }

  @Override
  public ImportVocabularyResponse importFromExcel(MultipartFile file) {
    log.info("(importFromExcel) start");

    Map<String, WordTypeCache> wordTypeMap = wordTypeService.getAllWordTypeMap();

    List<TopicExcelData> topicDataList = vocabularyExcelHelper.parseExcelFile(file, wordTypeMap);

    int totalTopics = processTopics(topicDataList);
    int totalVocabularies;
    int totalMeanings;

    Map<String, Integer> vocabIdMap = processVocabularies(topicDataList);
    totalVocabularies = vocabIdMap.size();

    totalMeanings = processMeanings(topicDataList, vocabIdMap);

    return ImportVocabularyResponse.of(totalTopics, totalVocabularies, totalMeanings);
  }

  private VocabularyFilterRequest cloneRequest(VocabularyFilterRequest original) {
    VocabularyFilterRequest clone = new VocabularyFilterRequest();
    clone.setKeyword(original.getKeyword());
    clone.setTopicIds(original.getTopicIds());
    clone.setLevelIds(original.getLevelIds());
    clone.setFavoritesOnly(original.getFavoritesOnly());
    clone.setSort(original.getSort());
    clone.setPage(original.getPage());
    clone.setSize(original.getSize());
    clone.setUserId(original.getUserId());
    return clone;
  }

  private int processTopics(List<TopicExcelData> topicDataList) {
    List<String> topicNames = topicDataList.stream()
          .map(data -> data.getTopic().getName())
          .toList();

    Map<String, Integer> existingTopicIds = topicService.findTopicsByNames(topicNames);

    List<Topic> newTopics = new ArrayList<>();

    for (TopicExcelData topicData : topicDataList) {
      Topic topic = topicData.getTopic();
      String topicNameLower = topic.getName().toLowerCase();

      if (!existingTopicIds.containsKey(topicNameLower)) {
        newTopics.add(topic);
      } else {
        topic.setId(existingTopicIds.get(topicNameLower));
      }
    }

    List<Topic> savedTopics = topicService.save(newTopics);

    Map<String, Integer> newTopicIds = savedTopics.stream()
          .collect(toMap(topic -> topic.getName().toLowerCase(), Topic::getId));

    for (TopicExcelData topicData : topicDataList) {
      Topic topic = topicData.getTopic();
      if (topic.getId() == null) {
        String topicNameLower = topic.getName().toLowerCase();
        if (newTopicIds.containsKey(topicNameLower)) {
          topic.setId(newTopicIds.get(topicNameLower));
        }
      }
    }

    return savedTopics.size();
  }

  private Map<String, Integer> processVocabularies(List<TopicExcelData> topicDataList) {
    List<Vocabulary> allVocabularies = new ArrayList<>();

    for (TopicExcelData topicData : topicDataList) {
      Integer topicId = topicData.getTopic().getId();

      if (topicId != null) {
        for (VocabularyExcelData vocabData : topicData.getVocabularies()) {
          Vocabulary vocabulary = vocabData.getVocabulary();
          vocabulary.setTopicId(topicId);
          allVocabularies.add(vocabulary);
        }
      }
    }

    return vocabularyService.saveVocabularies(allVocabularies);
  }

  private int processMeanings(List<TopicExcelData> topicDataList, Map<String, Integer> vocabIdMap) {
    List<VocabularyMeaning> allMeanings = new ArrayList<>();

    for (TopicExcelData topicData : topicDataList) {
      Integer topicId = topicData.getTopic().getId();

      if (topicId != null) {
        for (VocabularyExcelData vocabData : topicData.getVocabularies()) {
          Vocabulary vocabulary = vocabData.getVocabulary();
          String vocabKey = vocabulary.getWord().toLowerCase() + "-" + topicId;
          Integer vocabId = vocabIdMap.get(vocabKey);

          if (vocabId != null) {
            for (VocabularyMeaning meaning : vocabData.getMeanings()) {
              meaning.setVocabularyId(vocabId);
              allMeanings.add(meaning);
            }
          }
        }
      }
    }

    return vocabularyMeaningService.saveMeanings(allMeanings);
  }

  /**
   * Helper Methods for Vocabulary Create/Update/Delete Operations
   */
  
  private void validateVocabularyCreationRequest(VocabularyCreationRequest request) {
    if (!StringUtils.hasText(request.getWord())) {
      throw new IllegalArgumentException("Word is required");
    }
    
    if (request.getTopicId() == null) {
      throw new IllegalArgumentException("Topic ID is required");
    }
  }
  
  private Vocabulary createVocabularyFromRequest(VocabularyCreationRequest request) {
    Vocabulary vocabulary = new Vocabulary();
    vocabulary.setWord(request.getWord());
    vocabulary.setPronunciation(request.getPronunciation());
    vocabulary.setImageUrl(request.getImageUrl());
    vocabulary.setAudioUrl(request.getAudioUrl());
    vocabulary.setNotes(request.getNotes());
    vocabulary.setPublicNotes(request.getPublicNotes());
    vocabulary.setTopicId(request.getTopicId());
    vocabulary.setLevelId(request.getLevelId());
    vocabulary.setToeicScoreRange(request.getToeicScoreRange());
    
    if (StringUtils.hasText(request.getStatus())) {
      try {
        vocabulary.setStatus(Vocabulary.VocabularyStatus.valueOf(request.getStatus()));
      } catch (IllegalArgumentException e) {
        log.warn("Invalid status provided: {}. Using default ACTIVE status.", request.getStatus());
        vocabulary.setStatus(Vocabulary.VocabularyStatus.ACTIVE);
      }
    } else {
      vocabulary.setStatus(Vocabulary.VocabularyStatus.ACTIVE);
    }
    
    return vocabulary;
  }
  
  private void updateVocabularyFromRequest(Vocabulary vocabulary, VocabularyCreationRequest request) {
    vocabulary.setWord(request.getWord());
    vocabulary.setPronunciation(request.getPronunciation());
    vocabulary.setImageUrl(request.getImageUrl());
    vocabulary.setAudioUrl(request.getAudioUrl());
    vocabulary.setNotes(request.getNotes());
    vocabulary.setPublicNotes(request.getPublicNotes());
    vocabulary.setTopicId(request.getTopicId());
    vocabulary.setLevelId(request.getLevelId());
    vocabulary.setToeicScoreRange(request.getToeicScoreRange());
    
    if (StringUtils.hasText(request.getStatus())) {
      try {
        vocabulary.setStatus(Vocabulary.VocabularyStatus.valueOf(request.getStatus()));
      } catch (IllegalArgumentException e) {
        log.warn("Invalid status provided: {}. Not updating status.", request.getStatus());
      }
    }
  }
  
  private void processRelatedEntities(VocabularyCreationRequest request, Integer vocabularyId) {
    // Save meanings
    if (request.getMeanings() != null && !request.getMeanings().isEmpty()) {
      List<VocabularyMeaning> meanings = request.getMeanings().stream()
            .map(dto -> {
              VocabularyMeaning meaning = new VocabularyMeaning();
              meaning.setVocabularyId(vocabularyId);
              meaning.setWordTypeId(dto.getWordType() != null ? dto.getWordType().getId() : null);
              meaning.setMeaningEnglish(dto.getMeaningEnglish());
              meaning.setMeaningVietnamese(dto.getMeaningVietnamese());
              return meaning;
            })
            .toList();
      vocabularyMeaningService.saveMeanings(meanings);
    }
    
    // Save examples
    if (request.getExamples() != null && !request.getExamples().isEmpty()) {
      List<Example> examples = request.getExamples().stream()
            .map(dto -> {
              Example example = new Example();
              example.setVocabularyId(vocabularyId);
              example.setExampleEnglish(dto.getExampleEnglish());
              example.setExampleVietnamese(dto.getExampleVietnamese());
              example.setAudioUrl(dto.getAudioUrl());
              return example;
            })
            .toList();
      exampleService.saveExamples(examples);
    }
    
    // Save synonyms
    if (request.getSynonyms() != null && !request.getSynonyms().isEmpty()) {
      List<Synonym> synonyms = request.getSynonyms().stream()
            .map(dto -> {
              Synonym synonym = new Synonym();
              synonym.setVocabularyId(vocabularyId);
              synonym.setSynonym(dto.getSynonym());
              return synonym;
            })
            .toList();
      synonymService.saveSynonyms(synonyms);
    }
    
    // Save antonyms
    if (request.getAntonyms() != null && !request.getAntonyms().isEmpty()) {
      List<Antonym> antonyms = request.getAntonyms().stream()
            .map(dto -> {
              Antonym antonym = new Antonym();
              antonym.setVocabularyId(vocabularyId);
              antonym.setAntonym(dto.getAntonym());
              return antonym;
            })
            .toList();
      antonymService.saveAntonyms(antonyms);
    }
    
    // Save related words
    if (request.getRelatedWords() != null && !request.getRelatedWords().isEmpty()) {
      List<RelatedWord> relatedWords = request.getRelatedWords().stream()
            .map(dto -> {
              RelatedWord relatedWord = new RelatedWord();
              relatedWord.setVocabularyId(vocabularyId);
              relatedWord.setRelatedWord(dto.getRelatedWord());
              return relatedWord;
            })
            .toList();
      relatedWordService.saveRelatedWords(relatedWords);
    }
    
    // Save common structures
    if (request.getCommonStructures() != null && !request.getCommonStructures().isEmpty()) {
      List<CommonStructure> commonStructures = request.getCommonStructures().stream()
            .map(dto -> {
              CommonStructure commonStructure = new CommonStructure();
              commonStructure.setVocabularyId(vocabularyId);
              commonStructure.setStructureEnglish(dto.getStructureEnglish());
              commonStructure.setStructureVietnamese(dto.getStructureVietnamese());
              return commonStructure;
            })
            .toList();
      commonStructureService.saveCommonStructures(commonStructures);
    }
  }
  
  private void deleteRelatedEntities(Integer vocabularyId) {
    vocabularyMeaningService.deleteByVocabularyId(vocabularyId);
    exampleService.deleteByVocabularyId(vocabularyId);
    synonymService.deleteByVocabularyId(vocabularyId);
    antonymService.deleteByVocabularyId(vocabularyId);
    relatedWordService.deleteByVocabularyId(vocabularyId);
    commonStructureService.deleteByVocabularyId(vocabularyId);
  }
}
