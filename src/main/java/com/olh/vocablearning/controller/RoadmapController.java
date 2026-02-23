package com.olh.vocablearning.controller;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.response.roadmap.RoadMapResponse;
import com.olh.vocablearning.dto.response.roadmap.RoadmapStageResponse;
import com.olh.vocablearning.service.RoadmapService;
import com.olh.vocablearning.utils.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/roadmaps")
@RequiredArgsConstructor
public class RoadmapController {
    private final RoadmapService roadmapService;

    @GetMapping("")
    public GeneralResponse<List<RoadMapResponse>> getRoadmaps(
        @RequestParam(value = "is_feature", required = false) Boolean isFeature) {
        List<RoadMapResponse> data = roadmapService.getRoadMap(isFeature);
        return GeneralResponse.ofSuccess(
            SUCCESS, data
        );
    }

    @GetMapping("/{id}/stages")
    public GeneralResponse<List<RoadmapStageResponse>> getRoadmapStages(@PathVariable("id") Long roadmapId) {
        Integer userId = AuthUtils.getCurrentUserId();
        List<RoadmapStageResponse> data = roadmapService.getStage(userId.longValue(), roadmapId);
        return GeneralResponse.ofSuccess(SUCCESS, data);
    }

    @PostMapping("/{id}/stages")
    public GeneralResponse<Boolean> initUserRoadmapStage(@PathVariable("id") Long roadmapId) {
        Integer userId = AuthUtils.getCurrentUserId();
        return GeneralResponse.ofSuccess(SUCCESS,
            roadmapService.initUserRoadmapStage(userId.longValue(), roadmapId));
    }

    @PostMapping("/stages/{id}")
    public GeneralResponse<Boolean> completeStage(@PathVariable("id") Long stageId) {
        Integer userId = AuthUtils.getCurrentUserId();
        return GeneralResponse.ofSuccess(SUCCESS, roadmapService.completeStage(userId, stageId));
    }

} 