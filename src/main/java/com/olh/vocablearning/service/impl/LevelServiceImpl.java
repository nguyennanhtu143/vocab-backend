package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.response.LevelResponse;
import com.olh.vocablearning.entity.level.Level;
import com.olh.vocablearning.repository.level.LevelRepository;
import com.olh.vocablearning.service.LevelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LevelServiceImpl implements LevelService {

  private final LevelRepository levelRepository;

  @Override
  public Optional<Level> findById(Integer id) {
    return levelRepository.findById(id);
  }

  @Override
  public List<Level> findAll() {
    return levelRepository.findByOrderByMinScoreAsc();
  }

  @Override
  public List<Level> findAllOrderByMinScoreAsc() {
    return levelRepository.findByOrderByMinScoreAsc();
  }

  @Override
  public List<Level> save(List<Level> levels) {
    if (levels == null || levels.isEmpty()) {
      return List.of();
    }

    return levelRepository.saveAll(levels);
  }

  @Override
  public PageResponse<LevelResponse> findAllWithWordCount() {
    log.info("(findAllWithWordCount) - Start");

    List<LevelResponse> levels = levelRepository.findAllWithWordCount();

    return PageResponse.of(levels, levels.size());
  }
}
