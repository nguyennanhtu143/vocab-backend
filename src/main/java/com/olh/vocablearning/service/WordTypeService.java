package com.olh.vocablearning.service;


import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.response.WordTypeResponse;
import com.olh.vocablearning.dto.wordtype.WordTypeCache;
import com.olh.vocablearning.entity.vocabulary.WordType;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface WordTypeService {
  Optional<WordType> findById(Integer id);

  List<WordType> findAll();

  Map<String, WordTypeCache> getAllWordTypeMap();
  
  PageResponse<WordTypeResponse> findAllWordTypes();
}
