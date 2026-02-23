package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.exercise.ExerciseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExerciseTypeRepository extends JpaRepository<ExerciseType, Integer> {
} 