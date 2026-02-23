package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.mocktest.TestSessionAnswer;

import java.util.List;

public interface SM2IntegrationService {
    
    /**
     * Get list of question IDs that need review for a user
     * @param userId the user ID
     * @return list of question IDs for review
     */
    List<Integer> getReviewQuestions(Integer userId);
    
    /**
     * Update learning progress in SM-2 system
     * @param userId the user ID
     * @param answers the test session answers
     */
    void updateLearningProgress(Integer userId, List<TestSessionAnswer> answers);
    
    /**
     * Initialize learning history for new questions
     * @param userId the user ID
     * @param questionIds the question IDs to initialize
     */
    void initializeLearningHistory(Integer userId, List<Integer> questionIds);
} 