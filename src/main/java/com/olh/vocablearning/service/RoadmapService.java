package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.response.roadmap.RoadMapResponse;
import com.olh.vocablearning.dto.response.roadmap.RoadmapStageResponse;
import java.util.List;

public interface RoadmapService {
    List<RoadMapResponse> getRoadMap(Boolean isFeature);
    List<RoadmapStageResponse> getStage(Long userId, Long roadmapId);
    Boolean initUserRoadmapStage (Long userId, Long roadmapId);
    Boolean completeStage(Integer userId, Long stageId);
} 