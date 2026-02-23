package com.olh.vocablearning.repository.topic;

import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.entity.topic.Topic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Integer> {
  Optional<Topic> findByName(String name);

  List<Topic> findByNameIn(List<String> names);

  @Query("""
        SELECT new com.olh.vocablearning.dto.response.topic.TopicResponse(
            t.id,
            t.name,
            t.description,
            t.imageUrl,
            t.orderIndex,
            t.isActive,
            (SELECT COUNT(v) FROM Vocabulary v WHERE v.topicId = t.id AND v.status = 'ACTIVE'),
             t.lastUpdatedBy,
             t.lastUpdatedAt
        )
        FROM Topic t
        WHERE t.isActive = true
        ORDER BY t.orderIndex ASC
        """)
  List<TopicResponse> findActiveTopicsWithWordCount();

  @Query("""
        SELECT new com.olh.vocablearning.dto.response.topic.TopicResponse(
            t.id,
            t.name,
            t.description,
            t.imageUrl,
            t.orderIndex,
            t.isActive,
            (SELECT COUNT(v) FROM Vocabulary v WHERE v.topicId = t.id AND v.status = 'ACTIVE'),
             t.lastUpdatedBy,
             t.lastUpdatedAt
        )
        FROM Topic t
        WHERE t.isActive = true AND t.id = :id
        """)
  Optional<TopicResponse> findByIdWithWordCount(Integer id);

  @Query("""
        SELECT new com.olh.vocablearning.dto.response.topic.TopicResponse(
            t.id,
            t.name,
            t.description,
            t.imageUrl,
            t.orderIndex,
            t.isActive,
            (SELECT COUNT(v) FROM Vocabulary v WHERE v.topicId = t.id AND v.status = 'ACTIVE'),
             t.lastUpdatedBy,
             t.lastUpdatedAt
        )
        FROM Topic t
        WHERE (:keyword IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY t.orderIndex ASC, t.createdAt DESC 
        """)
  Page<TopicResponse> filter(@Param("keyword") String keyword, Pageable pageable);

  List<Topic> findAllByIsActive(Boolean isActive);
}
