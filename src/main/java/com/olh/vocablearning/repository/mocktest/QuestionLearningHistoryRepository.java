package com.olh.vocablearning.repository.mocktest;

import com.olh.vocablearning.entity.mocktest.QuestionLearningHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionLearningHistoryRepository extends JpaRepository<QuestionLearningHistory, Integer> {
    
    Optional<QuestionLearningHistory> findByUserIdAndQuestionId(Long userId, Long questionId);
    
    List<QuestionLearningHistory> findByUserId(Long userId);
    
    @Query("""
        SELECT qlh.questionId FROM QuestionLearningHistory qlh 
        WHERE qlh.userId = :userId 
        AND qlh.nextReviewDate <= :currentTime
        ORDER BY qlh.nextReviewDate ASC
        """)
    List<Long> findQuestionIdsForReview(
        @Param("userId") Long userId, 
        @Param("currentTime") LocalDateTime currentTime
    );
    
    @Query("""
        SELECT qlh.questionId FROM QuestionLearningHistory qlh 
        WHERE qlh.userId = :userId 
        AND qlh.nextReviewDate <= :currentTime
        ORDER BY qlh.nextReviewDate ASC
        LIMIT :limit
        """)
    List<Integer> findQuestionIdsForReviewWithLimit(
        @Param("userId") Integer userId,
        @Param("currentTime") LocalDateTime currentTime,
        @Param("limit") int limit
    );
    
    @Query("""
        SELECT COUNT(qlh) FROM QuestionLearningHistory qlh 
        WHERE qlh.userId = :userId 
        AND qlh.nextReviewDate <= :currentTime
        """)
    Long countQuestionsForReview(
        @Param("userId") Long userId, 
        @Param("currentTime") LocalDateTime currentTime
    );
    
    @Query("""
        SELECT COUNT(qlh) FROM QuestionLearningHistory qlh 
        WHERE qlh.userId = :userId 
        AND qlh.status = :status
        """)
    Long countByUserIdAndStatus(
        @Param("userId") Long userId, 
        @Param("status") QuestionLearningHistory.LearningStatus status
    );
    
    @Query("""
        SELECT AVG(qlh.easeFactor) FROM QuestionLearningHistory qlh 
        WHERE qlh.userId = :userId
        """)
    Double getAverageEaseFactorByUserId(@Param("userId") Long userId);
    
    List<QuestionLearningHistory> findByUserIdAndQuestionIdIn(Long userId, List<Long> questionIds);
} 