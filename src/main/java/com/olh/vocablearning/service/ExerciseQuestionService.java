package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.exercise.ExerciseQuestion;
import com.olh.vocablearning.entity.exercise.key.ExerciseQuestionId;

import java.util.List;

public interface ExerciseQuestionService {
    
    List<ExerciseQuestion> saveAll(List<ExerciseQuestion> exerciseQuestions);
    
    List<ExerciseQuestion> findAllByExerciseId(Integer exerciseId);
    
    List<Integer> findQuestionIdsByExerciseId(Integer exerciseId);
    
    void deleteByExerciseId(Integer exerciseId);
    
    void deleteByQuestionId(Integer questionId);
    
    void deleteAll(List<ExerciseQuestion> exerciseQuestions);
} 