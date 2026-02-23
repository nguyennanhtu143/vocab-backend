package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.roadmap.Stage;
import com.olh.vocablearning.entity.roadmap.UserRoadmapStage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRoadmapStageRepository extends JpaRepository<UserRoadmapStage, Long> {

  UserRoadmapStage findFirstByUserIdAndRoadmapIdAndIsActive(Long userId, Long roadmapId,
      Byte isActive);
      
  UserRoadmapStage findFirstByUserIdAndStageIdAndIsActive(Long userId, Long stageId, Byte isActive);
  
  @Query("SELECT urs FROM UserRoadmapStage urs WHERE urs.userId = :userId AND urs.roadmapId = :roadmapId AND urs.stageId > :stageId AND urs.isActive = 1 ORDER BY urs.stageId ASC LIMIT 1")
  UserRoadmapStage findFirstByUserIdAndGreaterThanStageIdAndIsStatus(@Param("userId") Long userId, @Param("roadmapId") Long roadmapId, @Param("stageId") Long stageId);
}
