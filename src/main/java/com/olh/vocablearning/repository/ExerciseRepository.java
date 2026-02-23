package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.exercise.Exercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    @Query("SELECT e FROM Exercise e WHERE " +
           "(:topicId IS NULL OR e.topicId = :topicId) AND " +
           "(:levelId IS NULL OR e.levelId = :levelId) AND " +
           "(:exerciseTypeId IS NULL OR e.exerciseTypeId = :exerciseTypeId) AND " +
           "(:isActive IS NULL OR e.isActive = :isActive) AND " +
           "(:searchText IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :searchText, '%')))")
    Page<Exercise> findByFilters(
        @Param("topicId") Integer topicId,
        @Param("levelId") Integer levelId,
        @Param("exerciseTypeId") Integer exerciseTypeId,
        @Param("isActive") Boolean isActive,
        @Param("searchText") String searchText,
        Pageable pageable
    );
}