package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.LearningGoalRequest;
import com.olh.vocablearning.dto.response.LearningGoalResponse;

import java.util.List;

public interface LearningGoalService {

    LearningGoalResponse createLearningGoal(LearningGoalRequest request);

    LearningGoalResponse getLearningGoalById(Long id);

    List<LearningGoalResponse> getLearningGoalsByUserId(Long userId);

    LearningGoalResponse updateLearningGoal(Long id, LearningGoalRequest request);

    void deleteLearningGoal(Long id);

    // Add other business logic methods here
} 