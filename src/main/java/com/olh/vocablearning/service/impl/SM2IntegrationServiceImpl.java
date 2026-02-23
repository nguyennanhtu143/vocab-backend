package com.olh.vocablearning.service.impl;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.mocktest.TestSessionAnswer;
import com.olh.vocablearning.service.SM2IntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SM2IntegrationServiceImpl implements SM2IntegrationService {

    private final RestTemplate restTemplate;

    //@Value("${app.sm2-service.base-url:http://localhost:8001}")
    @Value("${app.mock-test.sm2-service.base-url}")
    private String sm2ServiceBaseUrl;

    @Value("${app.mock-test.sm2-service.timeout}")
    private int timeout;

    @Value("${app.mock-test.sm2-service.retry-attempts}")
    private int retryAttempts;

    @Override
    public List<Integer> getReviewQuestions(Integer userId) {
        log.info("(getReviewQuestions) userId: {}", userId);

        try {
            String url = sm2ServiceBaseUrl + "/api/sm2/review-questions/" + userId;
            
            ResponseEntity<SM2ReviewQuestionsResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                SM2ReviewQuestionsResponse.class
            );

            if (response.getBody() != null && response.getBody().questionIds != null) {
                log.info("(getReviewQuestions) Retrieved {} questions from SM-2 service", 
                    response.getBody().questionIds.size());
                return response.getBody().questionIds;
            }

            return List.of();
        } catch (Exception e) {
            log.error("(getReviewQuestions) Failed to get review questions from SM-2 service: {}", e.getMessage());
            throw new RuntimeException("Failed to communicate with SM-2 service", e);
        }
    }

    @Override
    public void updateLearningProgress(Integer userId, List<TestSessionAnswer> answers) {
        log.info("(updateLearningProgress) userId: {}, answersCount: {}", userId, answers.size());

        try {
            String url = sm2ServiceBaseUrl + "/api/sm2/update-multiple";

            List<SM2QuestionResult> results = answers.stream()
                .map(answer -> new SM2QuestionResult(answer.getQuestionId(), answer.getIsCorrect()))
                .collect(Collectors.toList());

            SM2UpdateRequest request = new SM2UpdateRequest(userId, results);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<SM2UpdateRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<SM2UpdateResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                SM2UpdateResponse.class
            );

            if (response.getBody() != null && "success".equals(response.getBody().status)) {
                log.info("(updateLearningProgress) Successfully updated {} questions in SM-2 service", 
                    response.getBody().updatedCount);
            } else {
                log.warn("(updateLearningProgress) SM-2 service returned unexpected response: {}", response.getBody());
            }

        } catch (Exception e) {
            log.error("(updateLearningProgress) Failed to update learning progress in SM-2 service: {}", e.getMessage());
            throw new RuntimeException("Failed to update SM-2 learning progress", e);
        }
    }

    @Override
    public void initializeLearningHistory(Integer userId, List<Integer> questionIds) {
        log.info("(initializeLearningHistory) userId: {}, questionCount: {}", userId, questionIds.size());

        try {
            String url = sm2ServiceBaseUrl + "/api/sm2/initialize";

            SM2InitializeRequest request = new SM2InitializeRequest(userId, questionIds);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<SM2InitializeRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<SM2UpdateResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                SM2UpdateResponse.class
            );

            if (response.getBody() != null && "success".equals(response.getBody().status)) {
                log.info("(initializeLearningHistory) Successfully initialized {} questions in SM-2 service", 
                    response.getBody().updatedCount);
            }

        } catch (Exception e) {
            log.error("(initializeLearningHistory) Failed to initialize learning history: {}", e.getMessage());
            // Don't throw exception for initialization failure
        }
    }

    // DTOs for SM-2 service communication
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    private static class SM2ReviewQuestionsResponse {
        public List<Integer> questionIds;
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    private static class SM2UpdateRequest {
        public Integer userId;
        public List<SM2QuestionResult> results;

        public SM2UpdateRequest(Integer userId, List<SM2QuestionResult> results) {
            this.userId = userId;
            this.results = results;
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    private static class SM2QuestionResult {
        public Integer questionId;
        public Boolean isCorrect;

        public SM2QuestionResult(Integer questionId, Boolean isCorrect) {
            this.questionId = questionId;
            this.isCorrect = isCorrect;
        }
    }

    private static class SM2InitializeRequest {
        public Integer userId;
        public List<Integer> questionIds;

        public SM2InitializeRequest(Integer userId, List<Integer> questionIds) {
            this.userId = userId;
            this.questionIds = questionIds;
        }
    }

    private static class SM2UpdateResponse {
        public Integer updatedCount;
        public String status;
    }
} 