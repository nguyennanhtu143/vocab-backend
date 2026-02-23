package com.olh.vocablearning.repository;

import com.olh.vocablearning.dto.response.roadmap.RoadmapStageResponse;
import com.olh.vocablearning.entity.roadmap.Stage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StageRepository extends JpaRepository<Stage, Long> {
    
    @Query("SELECT new com.olh.vocablearning.dto.response.roadmap.RoadmapStageResponse(" +
           "s.id, s.title, s.roadmapId, urs.userId, s.description, s.wordCount, s.passThreshold, urs.learningStatus, l.flashcardId) " +
           "FROM Stage s " +
           "LEFT JOIN UserRoadmapStage urs ON s.id = urs.stageId AND urs.isActive = 1 " +
           "LEFT JOIN Lesson l ON s.id = l.stageId AND l.isActive = 1 " +
           "WHERE s.roadmapId = :roadmapId AND (urs.userId = :userId OR urs.userId IS NULL) AND s.isActive = 1")
    List<RoadmapStageResponse> getStage(@Param("roadmapId") Long roadmapId, @Param("userId") Long userId);

    List<Stage> findByRoadmapIdAndIsActive(Long roadmapId, Byte isActive);
} 