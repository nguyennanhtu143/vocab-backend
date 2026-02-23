package com.olh.vocablearning.repository;

import com.olh.vocablearning.constants.DifficultEnum;
import com.olh.vocablearning.entity.exercise.Question;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
  List<Question> findByExerciseId(int exerciseId);
  List<Question> findByExerciseId(Integer exerciseId);
  
  @Query("SELECT q FROM Question q WHERE q.id IN :questionIds")
  List<Question> findByIds(@Param("questionIds") List<Integer> questionIds);
  
  /**
   * Find questions by difficulty and question type for mock test
   */
  @Query("SELECT q FROM Question q WHERE q.difficulty = :difficulty AND q.questionType = :questionType AND q.id NOT IN :excludeIds")
  List<Question> findByDifficultyAndQuestionTypeNotInIds(
      @Param("difficulty") DifficultEnum difficulty,
      @Param("questionType") String questionType,
      @Param("excludeIds") List<Integer> excludeIds
  );
  
  /**
   * Find questions by difficulty only, excluding specific IDs
   */
  @Query("SELECT q FROM Question q WHERE q.difficulty = :difficulty AND q.id NOT IN :excludeIds")
  List<Question> findByDifficultyNotInIds(
      @Param("difficulty") DifficultEnum difficulty,
      @Param("excludeIds") List<Integer> excludeIds
  );
  
  /**
   * Count questions by difficulty and question type
   */
  @Query("SELECT COUNT(q) FROM Question q WHERE q.difficulty = :difficulty AND q.questionType = :questionType AND q.id NOT IN :excludeIds")
  Long countByDifficultyAndQuestionTypeNotInIds(
      @Param("difficulty") DifficultEnum difficulty,
      @Param("questionType") String questionType,
      @Param("excludeIds") List<Integer> excludeIds
  );
}