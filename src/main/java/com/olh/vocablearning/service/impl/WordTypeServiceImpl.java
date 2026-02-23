package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.response.WordTypeResponse;
import com.olh.vocablearning.dto.wordtype.WordTypeCache;
import com.olh.vocablearning.entity.vocabulary.WordType;
import com.olh.vocablearning.repository.vocabulary.WordTypeRepository;
import com.olh.vocablearning.service.WordTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WordTypeServiceImpl implements WordTypeService {

  private final WordTypeRepository wordTypeRepository;

  @Override
  public Optional<WordType> findById(Integer id) {
    return wordTypeRepository.findById(id);
  }

  @Override
  public List<WordType> findAll() {
    return wordTypeRepository.findAll();
  }

  @Override
  public Map<String, WordTypeCache> getAllWordTypeMap() {
    List<WordType> wordTypes = wordTypeRepository.findAll();
    Map<String, WordTypeCache> wordTypeMap = new HashMap<>();

    for (WordType wordType : wordTypes) {
      WordTypeCache cache = new WordTypeCache();
      cache.setId(wordType.getId());
      cache.setName(wordType.getName());
      cache.setDisplayName(wordType.getDisplayName());

      wordTypeMap.put(wordType.getName().toLowerCase(), cache);
      wordTypeMap.put(wordType.getDisplayName().toLowerCase(), cache);
    }

    return wordTypeMap;
  }

  @Override
  public PageResponse<WordTypeResponse> findAllWordTypes() {
    log.info("(findAllWordTypes) - Start");
    
    List<WordType> wordTypes = wordTypeRepository.findAll();
    
    List<WordTypeResponse> wordTypeResponses = wordTypes.stream()
          .map(wordType -> WordTypeResponse.builder()
                .id(wordType.getId())
                .name(wordType.getName())
                .displayName(wordType.getDisplayName())
                .build())
          .collect(Collectors.toList());
    
    return PageResponse.of(wordTypeResponses, wordTypeResponses.size());
  }
}
