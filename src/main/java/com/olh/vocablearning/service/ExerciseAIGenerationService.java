package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.exercise.request.AIGenerateExerciseRequest;
import com.olh.vocablearning.dto.exercise.response.AIGenerateExerciseResponse;

public interface ExerciseAIGenerationService {
    AIGenerateExerciseResponse generateExerciseWithAI(AIGenerateExerciseRequest request);
} 