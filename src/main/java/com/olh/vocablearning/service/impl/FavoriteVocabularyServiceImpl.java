package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.entity.vocabulary.FavoriteVocabulary;
import com.olh.vocablearning.exception.FavoriteVocabularyNotFoundException;
import com.olh.vocablearning.repository.vocabulary.FavoriteVocabularyRepository;
import com.olh.vocablearning.service.FavoriteVocabularyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteVocabularyServiceImpl implements FavoriteVocabularyService {

  private final FavoriteVocabularyRepository favoriteVocabularyRepository;

  @Override
  public boolean isFavoriteVocabulary(Integer userId, Integer vocabularyId) {
    log.info("(isFavoriteVocabulary) userId: {}, vocabularyId: {}", userId, vocabularyId);
    return favoriteVocabularyRepository.existsByUserIdAndVocabularyId(userId, vocabularyId);
  }

  @Override
  public Optional<FavoriteVocabulary> findByUserIdAndVocabularyId(Integer userId, Integer vocabularyId) {
    log.info("(findByUserIdAndVocabularyId) userId: {}, vocabularyId: {}", userId, vocabularyId);
    return favoriteVocabularyRepository.findByUserIdAndVocabularyId(userId, vocabularyId);
  }

  @Override
  public FavoriteVocabulary findByUserIdAndVocabularyIdOrThrow(Integer userId, Integer vocabularyId) {
    log.info("(findByUserIdAndVocabularyIdOrThrow) userId: {}, vocabularyId: {}", userId, vocabularyId);
    return findByUserIdAndVocabularyId(userId, vocabularyId)
          .orElseThrow(() -> {
            log.error("(findByUserIdAndVocabularyIdOrThrow) not found vocabulary - userId: {}, vocabularyId: {}",
                  userId, vocabularyId);
            return new FavoriteVocabularyNotFoundException();
          });
  }

  @Override
  public List<Integer> findVocabularyIdsByUserId(Integer userId) {
    log.info("(findVocabularyIdsByUserId) userId: {}", userId);
    return favoriteVocabularyRepository.findVocabularyIdsByUserId(userId);
  }

  @Override
  public FavoriteVocabulary createFavorite(Integer userId, Integer vocabularyId) {
    log.info("(createFavorite) userId: {}, vocabularyId: {}", userId, vocabularyId);

    if (isFavoriteVocabulary(userId, vocabularyId)) {
      log.info("(createFavorite) Từ vựng đã tồn tại trong danh sách yêu thích - userId: {}, vocabularyId: {}",
            userId, vocabularyId);
      return findByUserIdAndVocabularyIdOrThrow(userId, vocabularyId);
    }

    FavoriteVocabulary favorite = new FavoriteVocabulary();
    favorite.setUserId(userId);
    favorite.setVocabularyId(vocabularyId);
    log.info("(createFavorite) Lưu từ vựng yêu thích mới - userId: {}, vocabularyId: {}", userId, vocabularyId);
    return favoriteVocabularyRepository.save(favorite);
  }

  @Override
  @Transactional
  public void removeFavorite(Integer userId, Integer vocabularyId) {
    log.info("(removeFavorite) userId: {}, vocabularyId: {}", userId, vocabularyId);
    favoriteVocabularyRepository.deleteByUserIdAndVocabularyId(userId, vocabularyId);
  }

  @Override
  public FavoriteVocabulary addToFavorites(Integer userId, Integer vocabularyId) {
    log.info("(addToFavorites) userId: {}, vocabularyId: {}", userId, vocabularyId);
    return createFavorite(userId, vocabularyId);
  }

  @Override
  @Transactional
  public void removeFromFavorites(Integer userId, Integer vocabularyId) {
    log.info("(removeFromFavorites) userId: {}, vocabularyId: {}", userId, vocabularyId);
    removeFavorite(userId, vocabularyId);
  }

  @Override
  public boolean isVocabularyFavoriteByUser(Integer userId, Integer vocabularyId) {
    return favoriteVocabularyRepository.findByUserIdAndVocabularyId(userId, vocabularyId).isPresent();
  }

  @Override
  public boolean isVocabularyFavorite(Integer userId, Integer vocabularyId) {
    return favoriteVocabularyRepository.existsByUserIdAndVocabularyId(userId, vocabularyId);
  }
}
