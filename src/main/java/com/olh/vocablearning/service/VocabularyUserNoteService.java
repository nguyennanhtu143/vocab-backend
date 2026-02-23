package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.vocabulary.VocabularyUserNote;

import java.util.List;
import java.util.Optional;

public interface VocabularyUserNoteService {
  boolean noteExistsForVocabulary(Integer userId, Integer vocabularyId);

  Optional<VocabularyUserNote> findByUserIdAndVocabularyId(Integer userId, Integer vocabularyId);

  VocabularyUserNote findByUserIdAndVocabularyIdOrThrow(Integer userId, Integer vocabularyId);

  List<VocabularyUserNote> findNotesByUserIdAndVocabularyIds(Integer userId, List<Integer> vocabularyIds);

  VocabularyUserNote createNote(Integer userId, Integer vocabularyId, String noteContent);

  VocabularyUserNote updateNote(Integer userId, Integer vocabularyId, String noteContent);

  VocabularyUserNote saveOrUpdateNote(Integer userId, Integer vocabularyId, String noteContent);

  String getUserNoteForVocabulary(Integer userId, Integer vocabularyId);
}
