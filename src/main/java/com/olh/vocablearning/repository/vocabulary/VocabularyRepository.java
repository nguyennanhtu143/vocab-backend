package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.dto.response.VocabularyResponse;
import com.olh.vocablearning.entity.topic.Topic;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import com.olh.vocablearning.repository.custom.VocabularyCustomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VocabularyRepository extends JpaRepository<Vocabulary, Integer>, VocabularyCustomRepository {

  @Query("SELECT v FROM Vocabulary v " +
        "LEFT JOIN FETCH Topic t ON v.topicId = t.id " +
        "LEFT JOIN FETCH Level l ON v.levelId = l.id " +
        "WHERE v.id = :id AND v.status <> 'DELETED'")
  Optional<Vocabulary> findByIdWithTopicAndLevel(@Param("id") Integer id);

  @Query("""
        SELECT new com.olh.vocablearning.dto.response.VocabularyResponse(
            v.id,
            v.word,
            v.pronunciation,
            v.imageUrl,
            v.audioUrl,
            v.notes,
            v.publicNotes,
            v.toeicScoreRange,
            v.status,
            CASE WHEN fv.id IS NOT NULL THEN true ELSE false END,
            vun.note,
            new com.olh.vocablearning.dto.topic.TopicDTO(t.id, t.name, t.description, t.imageUrl, t.orderIndex, t.isActive),
            new com.olh.vocablearning.dto.level.LevelDTO(l.id, l.name, l.description, l.minScore, l.maxScore)
        )
        FROM Vocabulary v
        LEFT JOIN Topic t ON v.topicId = t.id AND t.isActive = true
        LEFT JOIN Level l ON v.levelId = l.id
        LEFT JOIN FavoriteVocabulary fv ON v.id = fv.id AND fv.userId = :userId
        LEFT JOIN VocabularyUserNote vun ON v.id = vun.id AND vun.userId = :userId
        WHERE v.id = :id AND v.status <> 'DELETED'
        """)
  Optional<VocabularyResponse> findDetailById(@Param("id") Integer id, @Param("userId") Long userId);

  @Query("SELECT t FROM Topic t WHERE (:keyword IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
  Page<Topic> filter(@Param("keyword") String keyword, Pageable pageable);

  @Modifying
  @Query("UPDATE Vocabulary v SET v.topicId = NULL WHERE v.topicId = :topicId")
  void removeTopicReference(@Param("topicId") Integer topicId);

  @Query("SELECT v.word FROM Vocabulary v WHERE v.topicId = :topicId AND v.status <> 'DELETED'")
  List<String> findVocabularyWordByTopicId(Integer topicId);

  @Query("SELECT COUNT(v) FROM Vocabulary v WHERE v.status = 'ACTIVE'")
  Long countActiveVocabularies();
}
