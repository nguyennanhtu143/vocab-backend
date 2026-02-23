package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.request.LearningGoalRequest;
import com.olh.vocablearning.dto.response.LearningGoalResponse;
import com.olh.vocablearning.facade.LearningGoalFacadeService;
import com.olh.vocablearning.service.LearningGoalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningGoalFacadeServiceImpl implements LearningGoalFacadeService {

    private final LearningGoalService learningGoalService;

    @Override
    public LearningGoalResponse create(LearningGoalRequest request) {
        // Facade layer can add additional logic like validation, authorization checks before calling service
        log.info("Facade: Creating learning goal");
        return learningGoalService.createLearningGoal(request);
    }

    @Override
    public LearningGoalResponse update(Long id, LearningGoalRequest request) {
        log.info("Facade: Updating learning goal with id: {}", id);
        // TODO: Add authorization check here (e.g., using SecurityContextHolder to get current user)
        return learningGoalService.updateLearningGoal(id, request);
    }

    @Override
    public LearningGoalResponse get(Long id) {
        log.info("Facade: Getting learning goal with id: {}", id);
        return learningGoalService.getLearningGoalById(id);
    }

    @Override
    public List<LearningGoalResponse> getByUserId(Long userId) {
        log.info("Facade: Getting learning goals for user id: {}", userId);
        // Consider fetching for the *current authenticated user* instead of arbitrary userId in real scenarios
        return learningGoalService.getLearningGoalsByUserId(userId);
    }

    @Override
    public void delete(Long id) {
        log.info("Facade: Deleting learning goal with id: {}", id);
        // TODO: Add authorization check here
        learningGoalService.deleteLearningGoal(id);
    }
} 