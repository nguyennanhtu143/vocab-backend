package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.exercise.ExerciseQuestion;
import com.olh.vocablearning.entity.exercise.key.ExerciseQuestionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseQuestionRepository extends JpaRepository<ExerciseQuestion, ExerciseQuestionId> {
    
    @Query("SELECT eq FROM ExerciseQuestion eq WHERE eq.id.exerciseId = :exerciseId")
    List<ExerciseQuestion> findAllByExerciseId(@Param("exerciseId") Integer exerciseId);
    
    @Query("SELECT eq.id.questionId FROM ExerciseQuestion eq WHERE eq.id.exerciseId = :exerciseId")
    List<Integer> findQuestionIdsByExerciseId(@Param("exerciseId") Integer exerciseId);
} 