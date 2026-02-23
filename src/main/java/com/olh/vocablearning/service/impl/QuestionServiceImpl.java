package com.olh.vocablearning.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.olh.vocablearning.constants.DifficultEnum;
import com.olh.vocablearning.dto.exercise.request.CreateQuestionRequest;
import com.olh.vocablearning.dto.exercise.response.QuestionResponse;
import com.olh.vocablearning.entity.exercise.Question;
import com.olh.vocablearning.repository.QuestionRepository;
import com.olh.vocablearning.service.QuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionServiceImpl implements QuestionService {
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public Question findById(Integer id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
    }

    @Override
    public Question save(Question question) {
        return questionRepository.save(question);
    }

    @Override
    public Question toEntity(Integer exerciseId, CreateQuestionRequest request) {
        log.info("to entity question request: {}", request);

        Question question = new Question();
        question.setExerciseId(exerciseId);
        question.setQuestionText(request.getQuestionText());
        question.setQuestionType(request.getQuestionType());
        question.setDifficulty(DifficultEnum.valueOf(request.getDifficulty()));
        question.setExplanation(request.getExplanation());
        question.setOrderIndex(request.getOrderIndex());
        question.setImageUrl(request.getImageUrl());
        question.setAudioUrl(request.getAudioUrl());
        
        // Serialize words list to JSON string for word_ordering questions
        if (request.getWords() != null && !request.getWords().isEmpty()) {
            try {
                question.setWords(objectMapper.writeValueAsString(request.getWords()));
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize words list", e);
                question.setWords(null);
            }
        }

        return question;
    }

    @Override
    public QuestionResponse toResponse(Question question) {
        // Deserialize words from JSON string
        List<String> wordsList = null;
        if (question.getWords() != null && !question.getWords().isEmpty()) {
            try {
                wordsList = objectMapper.readValue(question.getWords(), new TypeReference<List<String>>() {});
            } catch (JsonProcessingException e) {
                log.error("Failed to deserialize words list", e);
                wordsList = null;
            }
        }
        
        return QuestionResponse.of(
            question.getId(),
            question.getExerciseId(),
            question.getQuestionText(),
            question.getQuestionType(),
            question.getExplanation(),
            question.getDifficulty().toString(),
            question.getOrderIndex(),
            question.getImageUrl(),
            question.getAudioUrl(),
            wordsList,
            question.getCreatedAt(),
            new ArrayList<>()
        );
    }

    @Override
    public List<Question> findByExerciseId(Integer exerciseId) {
        return questionRepository.findByExerciseId(exerciseId);
    }

    @Override
    public List<Question> findByIds(List<Integer> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return new ArrayList<>();
        }
        return questionRepository.findByIds(questionIds);
    }

    @Override
    public void delete(Question question) {
        questionRepository.delete(question);
    }

    @Override
    public List<Question> findAll() {
        return questionRepository.findAll();
    }
} 