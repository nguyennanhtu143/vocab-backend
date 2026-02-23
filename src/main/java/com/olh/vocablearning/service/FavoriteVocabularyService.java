package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.vocabulary.FavoriteVocabulary;

import java.util.List;
import java.util.Optional;

public interface FavoriteVocabularyService {
  boolean isFavoriteVocabulary(Integer userId, Integer vocabularyId);

  Optional<FavoriteVocabulary> findByUserIdAndVocabularyId(Integer userId, Integer vocabularyId);

  FavoriteVocabulary findByUserIdAndVocabularyIdOrThrow(Integer userId, Integer vocabularyId);

  List<Integer> findVocabularyIdsByUserId(Integer userId);

  FavoriteVocabulary createFavorite(Integer userId, Integer vocabularyId);

  void removeFavorite(Integer userId, Integer vocabularyId);

  FavoriteVocabulary addToFavorites(Integer userId, Integer vocabularyId);

  void removeFromFavorites(Integer userId, Integer vocabularyId);

  boolean isVocabularyFavoriteByUser(Integer userId, Integer vocabularyId);

  boolean isVocabularyFavorite(Integer userId, Integer vocabularyId);
}
