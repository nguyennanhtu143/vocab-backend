package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.LearningGoalRequest;
import com.olh.vocablearning.dto.response.LearningGoalResponse;

import java.util.List;

public interface LearningGoalFacadeService {
    LearningGoalResponse create(LearningGoalRequest request);
    LearningGoalResponse update(Long id, LearningGoalRequest request);
    LearningGoalResponse get(Long id);
    List<LearningGoalResponse> getByUserId(Long userId);
    void delete(Long id);
} 