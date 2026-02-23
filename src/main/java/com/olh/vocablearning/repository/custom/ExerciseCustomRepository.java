package com.olh.vocablearning.repository.custom;

import com.olh.vocablearning.dto.request.exercise.ExerciseFilterRequest;
import com.olh.vocablearning.entity.exercise.Exercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExerciseCustomRepository {
    Page<Exercise> findExercisesWithFilter(ExerciseFilterRequest filter, Pageable pageable);
    Long countExercisesWithFilter(ExerciseFilterRequest filter);
} 