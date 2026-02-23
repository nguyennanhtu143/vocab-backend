package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.response.LevelResponse;
import com.olh.vocablearning.entity.level.Level;

import java.util.List;
import java.util.Optional;

public interface LevelService {
  Optional<Level> findById(Integer id);

  List<Level> findAllOrderByMinScoreAsc();

  List<Level> findAll();

  List<Level> save(List<Level> levels);

  PageResponse<LevelResponse> findAllWithWordCount();
}