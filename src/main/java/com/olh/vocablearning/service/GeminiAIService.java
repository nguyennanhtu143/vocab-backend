package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.exercise.request.AIGenerateExerciseRequest;
import com.olh.vocablearning.dto.exercise.response.AIGeneratedQuestion;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;

import java.util.List;

public interface GeminiAIService {
    List<AIGeneratedQuestion> generateQuestions(AIGenerateExerciseRequest request, 
                                               List<Vocabulary> vocabularies, 
                                               String topicName);
} 