package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.response.roadmap.RoadMapResponse;
import com.olh.vocablearning.dto.response.roadmap.RoadmapStageResponse;
import com.olh.vocablearning.entity.roadmap.Roadmap;
import com.olh.vocablearning.entity.roadmap.Stage;
import com.olh.vocablearning.entity.roadmap.UserRoadmapStage;
import com.olh.vocablearning.repository.RoadmapRepository;
import com.olh.vocablearning.repository.StageRepository;
import com.olh.vocablearning.repository.UserRoadmapStageRepository;
import com.olh.vocablearning.service.RoadmapService;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoadmapServiceImpl implements RoadmapService {
    private final RoadmapRepository roadmapRepository;
    
    private final StageRepository stageRepository;

    private final UserRoadmapStageRepository userRoadmapStageRepository;

    @Override
    public List<RoadMapResponse> getRoadMap(Boolean isFeature) {
        List<Roadmap> roadmaps;
        Byte isActive = 1;
        if (isFeature == null) {
            roadmaps = roadmapRepository.findByIsActive(isActive);
        } else {
            roadmaps = roadmapRepository.findByIsFeaturedAndIsActive(isFeature, isActive);
        }
        return roadmaps.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<RoadmapStageResponse> getStage(Long userId, Long roadmapId) {
        List<RoadmapStageResponse> responses =  stageRepository.getStage(roadmapId, userId);
        if (CollectionUtils.isEmpty(responses)) {
            return new ArrayList<>();
        }
        RoadmapStageResponse response = responses.getFirst();
//        if(Objects.isNull(response.getUserId())){
//            response.setLearningStatus(1);
//        }
        return responses;
    }

    @Override
    @Transactional
    public Boolean initUserRoadmapStage(Long userId, Long roadmapId) {
        log.info("ok");
        UserRoadmapStage userRoadmapStage = userRoadmapStageRepository.findFirstByUserIdAndRoadmapIdAndIsActive(
            userId, roadmapId,  (byte) 1);
        if (userRoadmapStage == null) {
            List<Stage> stages = stageRepository.findByRoadmapIdAndIsActive(
                roadmapId, (byte) 1
            );
            List<UserRoadmapStage> userRoadmapStages = stages.stream().map(item -> UserRoadmapStage.builder()
                .userId(userId)
                .roadmapId(roadmapId)
                .stageId(item.getId())
                .learningStatus(0)
                .bestTestScore(0)
                .isActive((byte) 1)
                .createdBy(userId)
                .updatedBy(userId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build()).toList();
            UserRoadmapStage userRoadmapStage1 = userRoadmapStages.getFirst();
            if (userRoadmapStage1.getLearningStatus().equals(0)) {
                userRoadmapStage1.setLearningStatus(1);
            }
            userRoadmapStageRepository.saveAll(userRoadmapStages);
        }

        return Boolean.TRUE;
    }

    @Override
    public Boolean completeStage(Integer userId, Long stageId) {
        UserRoadmapStage userRoadmapStage = userRoadmapStageRepository.findFirstByUserIdAndStageIdAndIsActive(
            userId.longValue(), stageId, (byte) 1);
        
        if (userRoadmapStage == null) {
            throw new RuntimeException("Thông tin bài học này không tồn tại");
        }
        
        // Update learningStatus = 3 cho stage hiện tại
        userRoadmapStage.setLearningStatus(3);
        userRoadmapStageRepository.save(userRoadmapStage);
        
        // Tìm stage tiếp theo và update learningStatus = 1
        UserRoadmapStage nextStage = userRoadmapStageRepository.findFirstByUserIdAndGreaterThanStageIdAndIsStatus(
            userId.longValue(), userRoadmapStage.getRoadmapId(), stageId);
        
        if (nextStage != null) {
            nextStage.setLearningStatus(1);
            userRoadmapStageRepository.save(nextStage);
        }
        
        return Boolean.TRUE;
    }

    private RoadMapResponse toResponse(Roadmap roadmap) {
        RoadMapResponse resp = new RoadMapResponse();
        resp.setId(roadmap.getId());
        resp.setTitle(roadmap.getTitle());
        resp.setDescription(roadmap.getDescription());
        resp.setDifficultyLevel(roadmap.getDifficultyLevel());
        resp.setTotalWords(roadmap.getTotalWords());
        resp.setEstimatedDurationDays(roadmap.getEstimatedDurationDays());
        resp.setCategory(roadmap.getCategory());
        resp.setIsFeatured(roadmap.getIsFeatured());
        return resp;
    }
} 