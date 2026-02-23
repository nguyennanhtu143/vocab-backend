package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.entity.exercise.ExerciseResult;
import com.olh.vocablearning.repository.ExerciseResultRepository;
import com.olh.vocablearning.service.ExerciseResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExerciseResultServiceImpl implements ExerciseResultService {

    private final ExerciseResultRepository exerciseResultRepository;

    @Override
    public List<ExerciseResult> findByExerciseId(Integer exerciseId) {
        return exerciseResultRepository.findByExerciseId(exerciseId);
    }

    @Override
    public Map<Integer, Integer> getAttemptsByExerciseIds(List<Integer> exerciseIds) {
        log.info("getAttemptsByExerciseIds exerciseIds: {}", exerciseIds);

        return exerciseResultRepository.countByExerciseIdIn(exerciseIds)
            .stream()
            .collect(Collectors.toMap(
                result -> result.getExerciseId(),
                result -> result.getAttemptCount().intValue()
            ));
    }

    @Override
    public Map<Integer, Double> getAverageScoresByExerciseIds(List<Integer> exerciseIds) {
        log.info("getAverageScoresByExerciseIds exerciseIds: {}", exerciseIds);

        return exerciseResultRepository.getAverageScoreByExerciseIdIn(exerciseIds)
            .stream()
            .collect(Collectors.toMap(
                result -> result.getExerciseId(),
                result -> result.getAverageScore() != null ? result.getAverageScore() : 0.0
            ));
    }

    @Override
    public Long countTotalUsers() {
        return exerciseResultRepository.countTotalUsers();
    }

    @Override
    public Double getOverallAverageScore() {
        return exerciseResultRepository.getOverallAverageScore();
    }

    @Override
    public Double getCompletionRate() {
        return exerciseResultRepository.getCompletionRate();
    }
} 