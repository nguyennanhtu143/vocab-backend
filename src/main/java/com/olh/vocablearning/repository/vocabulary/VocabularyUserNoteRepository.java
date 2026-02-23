package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.entity.vocabulary.VocabularyUserNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VocabularyUserNoteRepository extends JpaRepository<VocabularyUserNote, Integer> {

  Optional<VocabularyUserNote> findByUserIdAndVocabularyId(Integer userId, Integer vocabularyId);

  @Query("SELECT vun FROM VocabularyUserNote vun WHERE vun.userId = :userId AND vun.vocabularyId IN (:vocabularyIds)")
  List<VocabularyUserNote> findByUserIdAndVocabularyIdIn(@Param("userId") Integer userId, @Param("vocabularyIds") List<Integer> vocabularyIds);

  boolean existsByUserIdAndVocabularyId(Integer userId, Integer vocabularyId);

  @Query("SELECT vun.note FROM VocabularyUserNote vun WHERE vun.userId = :userId AND vun.vocabularyId = :vocabularyId")
  Optional<String> findNoteByUserAndVocabulary(@Param("userId") Integer userId, @Param("vocabularyId") Integer vocabularyId);
}