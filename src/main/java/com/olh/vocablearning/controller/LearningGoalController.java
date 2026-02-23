package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.LearningGoalRequest;
import com.olh.vocablearning.dto.response.LearningGoalResponse;
import com.olh.vocablearning.facade.LearningGoalFacadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.olh.vocablearning.constants.CommonConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/learning-goals")
@RequiredArgsConstructor
public class LearningGoalController {
    private final LearningGoalFacadeService learningGoalFacadeService;

    @PostMapping
    public GeneralResponse<LearningGoalResponse> create(@Valid @RequestBody LearningGoalRequest request) {
        log.info("(create) request: {}", request);
        // Ideally, createdBy should be set based on the authenticated user in the service/facade
        return GeneralResponse.ofSuccess(SUCCESS, learningGoalFacadeService.create(request));
    }

    @PutMapping("/{id}")
    public GeneralResponse<LearningGoalResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody LearningGoalRequest request) {
        log.info("(update) id: {}, request: {}", id, request);
        // Facade/Service should handle authorization (e.g., ensuring user owns the goal)
        return GeneralResponse.ofSuccess(SUCCESS, learningGoalFacadeService.update(id, request));
    }

    @GetMapping("/{id}")
    public GeneralResponse<LearningGoalResponse> get(@PathVariable Long id) {
        log.info("(get) id: {}", id);
        return GeneralResponse.ofSuccess(SUCCESS, learningGoalFacadeService.get(id));
    }

    @GetMapping("/users/{userId}")
    public GeneralResponse<List<LearningGoalResponse>> getByUserId(@PathVariable Long userId) {
        log.info("(getByUserId) userId: {}", userId);
        // Consider endpoint like /my-goals to get goals for the authenticated user
        return GeneralResponse.ofSuccess(SUCCESS, learningGoalFacadeService.getByUserId(userId));
    }

    @DeleteMapping("/{id}")
    public GeneralResponse<Void> delete(@PathVariable Long id) {
        log.info("(delete) id: {}", id);
        // Facade/Service should handle authorization
        learningGoalFacadeService.delete(id);
        return GeneralResponse.ofSuccess(SUCCESS, null);
    }
} 