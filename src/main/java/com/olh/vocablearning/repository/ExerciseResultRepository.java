package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.exercise.ExerciseResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseResultRepository extends JpaRepository<ExerciseResult, Integer> {
    List<ExerciseResult> findByExerciseId(Integer exerciseId);

    @Query("SELECT er.exerciseId as exerciseId, COUNT(er) as attemptCount " +
           "FROM ExerciseResult er " +
           "WHERE er.exerciseId IN :exerciseIds " +
           "GROUP BY er.exerciseId")
    List<ExerciseResultCount> countByExerciseIdIn(@Param("exerciseIds") List<Integer> exerciseIds);

    @Query("SELECT er.exerciseId as exerciseId, COALESCE(AVG(er.score), 0.0) as averageScore " +
           "FROM ExerciseResult er " +
           "WHERE er.exerciseId IN :exerciseIds " +
           "GROUP BY er.exerciseId")
    List<ExerciseResultAverage> getAverageScoreByExerciseIdIn(@Param("exerciseIds") List<Integer> exerciseIds);

    @Query("SELECT COUNT(DISTINCT er.userId) FROM ExerciseResult er")
    Long countTotalUsers();

    @Query("SELECT COALESCE(AVG(er.score), 0.0) FROM ExerciseResult er")
    Double getOverallAverageScore();

    @Query("SELECT COALESCE(COUNT(DISTINCT er.exerciseId) * 100.0 / NULLIF((SELECT COUNT(e) FROM Exercise e), 0), 0.0) " +
           "FROM ExerciseResult er")
    Double getCompletionRate();

    // Lấy các bài đang làm dở (score = null) group by exerciseId cho user
    List<ExerciseResult> findByUserIdAndCompletionStatus(Integer userId, String completionStatus);

    interface ExerciseResultCount {
        Integer getExerciseId();
        Long getAttemptCount();
    }

    interface ExerciseResultAverage {
        Integer getExerciseId();
        Double getAverageScore();
    }
} 