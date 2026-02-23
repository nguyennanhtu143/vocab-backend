package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.exercise.request.AIGenerateExerciseRequest;
import com.olh.vocablearning.dto.exercise.response.AIGenerateExerciseResponse;
import com.olh.vocablearning.dto.exercise.response.AIGeneratedQuestion;
import com.olh.vocablearning.entity.topic.Topic;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import com.olh.vocablearning.exception.ResourceNotFoundException;
import com.olh.vocablearning.repository.topic.TopicRepository;
import com.olh.vocablearning.repository.vocabulary.VocabularyRepository;
import com.olh.vocablearning.service.ExerciseAIGenerationService;
import com.olh.vocablearning.service.GeminiAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExerciseAIGenerationServiceImpl implements ExerciseAIGenerationService {
    
    private final GeminiAIService geminiAIService;
    private final VocabularyRepository vocabularyRepository;
    private final TopicRepository topicRepository;
    
    @Override
    public AIGenerateExerciseResponse generateExerciseWithAI(AIGenerateExerciseRequest request) {
        log.info("Starting AI exercise generation for topic {} with {} vocabularies", 
                request.getTopicId(), request.getVocabularyIds().size());
        
        // 1. Validate và lấy Topic
        Topic topic = topicRepository.findById(request.getTopicId())
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found with id: " + request.getTopicId()));
        
        // 2. Validate và lấy Vocabularies
        List<Vocabulary> vocabularies = vocabularyRepository.findAllById(request.getVocabularyIds());
        if (vocabularies.size() != request.getVocabularyIds().size()) {
            throw new ResourceNotFoundException("Some vocabularies not found");
        }
        
        // 3. Validate rằng tất cả vocabulary thuộc topic này
        List<Vocabulary> invalidVocabs = vocabularies.stream()
                .filter(vocab -> !vocab.getTopicId().equals(request.getTopicId()))
                .toList();
        
        if (!invalidVocabs.isEmpty()) {
            throw new IllegalArgumentException("Some vocabularies do not belong to the specified topic");
        }
        
        // 4. Gọi AI để tạo câu hỏi
        List<AIGeneratedQuestion> questions = geminiAIService.generateQuestions(request, vocabularies, topic.getName());
        
        // 5. Validate số lượng câu hỏi được tạo
        long multipleChoiceCount = questions.stream()
                .filter(q -> q.getType() == AIGeneratedQuestion.QuestionType.MULTIPLE_CHOICE)
                .count();
        long fillInBlankCount = questions.stream()
                .filter(q -> q.getType() == AIGeneratedQuestion.QuestionType.FILL_IN_BLANK)
                .count();
        long wordOrderingCount = questions.stream()
                .filter(q -> q.getType() == AIGeneratedQuestion.QuestionType.WORD_ORDERING)
                .count();
        
        log.info("AI generated {} multiple choice, {} fill-in-blank, and {} word-ordering questions", 
                multipleChoiceCount, fillInBlankCount, wordOrderingCount);
        
        // 6. Tạo response
        return AIGenerateExerciseResponse.builder()
                .title(generateExerciseTitle(topic.getName(), request.getDifficulty().name()))
                .description(generateExerciseDescription(topic.getName(), request))
                .topicId(topic.getId())
                .levelId(mapDifficultyToLevelId(request.getDifficulty()))
                .topicName(topic.getName())
                .totalQuestions(questions.size())
                .multipleChoiceCount((int) multipleChoiceCount)
                .fillInBlankCount((int) fillInBlankCount)
                .wordOrderingCount((int) wordOrderingCount)
                .difficulty(request.getDifficulty().getDescription())
                .questions(questions)
                .generatedAt(LocalDateTime.now())
                .vocabularyWords(vocabularies.stream().map(Vocabulary::getWord).toList())
                .build();
    }
    
    private String generateExerciseTitle(String topicName, String difficulty) {
        return String.format("Bài tập TOEIC - %s (%s)", topicName, difficulty);
    }
    
    private String generateExerciseDescription(String topicName, AIGenerateExerciseRequest request) {
        return String.format(
                "Bài tập TOEIC tự động tạo cho chủ đề %s với trình độ %s. " +
                "Gồm %d câu trắc nghiệm, %d câu điền từ và %d câu sắp xếp từ, tập trung vào từ vựng cốt lõi.",
                topicName,
                request.getDifficulty().getDescription(),
                request.getMultipleChoiceCount(),
                request.getFillInBlankCount(),
                request.getWordOrderingCount()
        );
    }
    
    /**
     * Map difficulty level từ AIGenerateExerciseRequest thành levelId
     * EASY -> 1, MEDIUM -> 2, HARD -> 3
     */
    private Integer mapDifficultyToLevelId(AIGenerateExerciseRequest.DifficultyLevel difficulty) {
        return switch (difficulty) {
            case EASY -> 1;
            case MEDIUM -> 2;
            case HARD -> 3;
        };
    }
} 