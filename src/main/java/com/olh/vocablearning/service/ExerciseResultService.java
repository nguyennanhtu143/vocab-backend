package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.exercise.ExerciseResult;

import java.util.List;
import java.util.Map;

public interface ExerciseResultService {
    List<ExerciseResult> findByExerciseId(Integer exerciseId);
    Map<Integer, Integer> getAttemptsByExerciseIds(List<Integer> exerciseIds);
    Map<Integer, Double> getAverageScoresByExerciseIds(List<Integer> exerciseIds);
    Long countTotalUsers();
    Double getOverallAverageScore();
    Double getCompletionRate();
}