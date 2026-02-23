package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.entity.exercise.ExerciseQuestion;
import com.olh.vocablearning.repository.ExerciseQuestionRepository;
import com.olh.vocablearning.service.ExerciseQuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExerciseQuestionServiceImpl implements ExerciseQuestionService {
    
    private final ExerciseQuestionRepository exerciseQuestionRepository;
    
    @Override
    @Transactional
    public List<ExerciseQuestion> saveAll(List<ExerciseQuestion> exerciseQuestions) {
        log.info("Saving {} exercise-question relationships", exerciseQuestions.size());
        return exerciseQuestionRepository.saveAll(exerciseQuestions);
    }
    
    @Override
    public List<ExerciseQuestion> findAllByExerciseId(Integer exerciseId) {
        log.info("Finding all exercise-question relationships for exercise id: {}", exerciseId);
        return exerciseQuestionRepository.findAllByExerciseId(exerciseId);
    }
    
    @Override
    public List<Integer> findQuestionIdsByExerciseId(Integer exerciseId) {
        log.info("Finding question ids for exercise id: {}", exerciseId);
        return exerciseQuestionRepository.findQuestionIdsByExerciseId(exerciseId);
    }
    
    @Override
    @Transactional
    public void deleteByExerciseId(Integer exerciseId) {
        log.info("Deleting all exercise-question relationships for exercise id: {}", exerciseId);
        List<ExerciseQuestion> exerciseQuestions = findAllByExerciseId(exerciseId);
        exerciseQuestionRepository.deleteAll(exerciseQuestions);
    }
    
    @Override
    @Transactional
    public void deleteByQuestionId(Integer questionId) {
        log.info("Deleting all exercise-question relationships for question id: {}", questionId);
        // Note: This would need a custom query in repository if you want to implement it
        // For now, we'll use a simple approach by finding all and filtering
        List<ExerciseQuestion> allRelationships = exerciseQuestionRepository.findAll();
        List<ExerciseQuestion> toDelete = allRelationships.stream()
                .filter(eq -> eq.getId().getQuestionId().equals(questionId))
                .toList();
        exerciseQuestionRepository.deleteAll(toDelete);
    }
    
    @Override
    @Transactional
    public void deleteAll(List<ExerciseQuestion> exerciseQuestions) {
        log.info("Deleting {} exercise-question relationships", exerciseQuestions.size());
        exerciseQuestionRepository.deleteAll(exerciseQuestions);
    }
} 