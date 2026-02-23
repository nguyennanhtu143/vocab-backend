package com.olh.vocablearning.repository.level;

import com.olh.vocablearning.dto.response.LevelResponse;
import com.olh.vocablearning.entity.level.Level;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LevelRepository extends JpaRepository<Level, Integer> {

  List<Level> findByOrderByMinScoreAsc();

  @Query("""
        SELECT new com.olh.vocablearning.dto.response.LevelResponse(
            l.id,
            l.name,
            l.description,
            l.minScore,
            l.maxScore,
            (SELECT COUNT(v) FROM Vocabulary v WHERE v.levelId = l.id AND v.status = 'ACTIVE')
        )
        FROM Level l
        ORDER BY l.minScore ASC
        """)
  List<LevelResponse> findAllWithWordCount();
}