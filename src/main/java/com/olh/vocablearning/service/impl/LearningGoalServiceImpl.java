package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.LearningGoalRequest;
import com.olh.vocablearning.dto.response.LearningGoalResponse;
import com.olh.vocablearning.entity.LearningGoal;
import com.olh.vocablearning.exception.LearningGoalNotFoundException;
import com.olh.vocablearning.repository.LearningGoalRepository;
import com.olh.vocablearning.service.LearningGoalService;
import com.olh.vocablearning.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningGoalServiceImpl implements LearningGoalService {

    private final LearningGoalRepository learningGoalRepository;
    // Assuming BaseEntityWithUpdater handles audit fields (createdAt, createdBy, etc.) via JPA Auditing

    @Override
    @Transactional
    public LearningGoalResponse createLearningGoal(LearningGoalRequest request) {
        log.info("Creating learning goal with request: {}", request);
        LearningGoal learningGoal = new LearningGoal();
        mapRequestToEntity(request, learningGoal);

        // Audit fields (createdBy, createdAt) should be handled by JPA Auditing
        LearningGoal savedGoal = learningGoalRepository.save(learningGoal);
        log.info("Successfully created learning goal with id: {}", savedGoal.getId());
        return LearningGoalResponse.from(savedGoal);
    }

    @Override
    public LearningGoalResponse getLearningGoalById(Long id) {
        log.debug("Fetching learning goal with id: {}", id);
        LearningGoal learningGoal = getEntityById(id);
        return LearningGoalResponse.from(learningGoal);
    }

    @Override
    public List<LearningGoalResponse> getLearningGoalsByUserId(Long userId) {
        log.debug("Fetching active learning goals for user id: {}", userId);
        Long currentTime = System.currentTimeMillis();
        List<LearningGoal> goals = learningGoalRepository.findActiveLearningGoalsByUserId(userId, currentTime);
        return goals.stream()
                .map(LearningGoalResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public LearningGoalResponse updateLearningGoal(Long id, LearningGoalRequest request) {
        log.info("Updating learning goal with id: {} and request: {}", id, request);
        LearningGoal existingGoal = getEntityById(id);

        // TODO: Add authorization check - ensure the user updating the goal is the owner (existingGoal.getCreatedBy())

        mapRequestToEntity(request, existingGoal);
        // Audit fields (lastUpdatedBy, lastUpdatedAt) should be handled by JPA Auditing

        LearningGoal updatedGoal = learningGoalRepository.save(existingGoal);
        log.info("Successfully updated learning goal with id: {}", updatedGoal.getId());
        return LearningGoalResponse.from(updatedGoal);
    }

    @Override
    @Transactional
    public void deleteLearningGoal(Long id) {
        log.info("Deleting learning goal with id: {}", id);
        LearningGoal learningGoal = getEntityById(id);

        // TODO: Add authorization check - ensure the user deleting the goal is the owner

        learningGoalRepository.delete(learningGoal);
        log.info("Successfully deleted learning goal with id: {}", id);
    }

    // --- Helper Methods ---

    private LearningGoal getEntityById(Long id) {
        return learningGoalRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Learning goal not found with id: {}", id);
                    return new LearningGoalNotFoundException(id);
                });
    }

    private void mapRequestToEntity(LearningGoalRequest request, LearningGoal entity) {
        entity.setGoalType(request.getGoalType());
        entity.setTargetValue(request.getTargetValue());
        entity.setStartDate(DateUtils.getStartOfDay(request.getStartDate()));
        entity.setEndDate(DateUtils.getEndOfDay(request.getEndDate()));
    }
} 