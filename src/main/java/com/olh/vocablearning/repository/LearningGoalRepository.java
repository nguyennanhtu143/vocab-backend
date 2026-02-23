package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.LearningGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningGoalRepository extends JpaRepository<LearningGoal, Long> {

    // Add custom query methods here if needed
    List<LearningGoal> findByCreatedBy(Long userId);

    @Query("SELECT lg FROM LearningGoal lg " +
           "WHERE lg.createdBy = :userId " +
           "AND :currentTime BETWEEN lg.startDate AND lg.endDate")
    List<LearningGoal> findActiveLearningGoalsByUserId(@Param("userId") Long userId,
                                                      @Param("currentTime") Long currentTime);

} 