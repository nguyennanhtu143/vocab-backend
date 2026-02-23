package com.olh.vocablearning.repository;

import com.olh.vocablearning.dto.response.progress.AccuracyResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardSessionCard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlashcardSessionCardRepository extends JpaRepository<FlashcardSessionCard, Integer> {
  Page<FlashcardSessionCard> findBySessionId(Integer sessionId, Pageable pageable);

  Optional<FlashcardSessionCard> findBySessionIdAndFlashcardId(Integer sessionId, Integer flashcardId);

  @Query("""
        SELECT COUNT(DISTINCT fsc.flashcardId) FROM FlashcardSessionCard fsc
        JOIN FlashcardSession fs on fsc.sessionId = fs.id
        WHERE fsc.isCorrect = true AND fsc.createdBy = :userId
        """)
  Long countTotalLearnedWords(Integer userId);

  @Query("""
        SELECT COUNT(DISTINCT fsc.flashcardId) FROM FlashcardSessionCard fsc
        JOIN FlashcardSession fs on fsc.sessionId = fs.id
        WHERE fsc.isCorrect = true AND fsc.createdBy = :userId
        AND fsc.createdAt >= :startOfDay
        AND fsc.createdAt < :endOfDay
        """)
  Long countWordsLearnedToday(Long startOfDay, Long endOfDay, Integer userId);

  @Query("SELECT COUNT(DISTINCT fs.deckId) FROM FlashcardSession fs " +
        "WHERE fs.status = 'COMPLETED' AND fs.userId = :userId")
  Long countCompletedDecks(Integer userId);

  @Query("SELECT COUNT(DISTINCT fd.id) FROM FlashcardDeck fd " +
        "WHERE fd.createdBy = :userId OR fd.isPublic = true")
  Long countTotalDecks(Integer userId);

  @Query("""
        SELECT COALESCE(SUM(fsc.answerTime), 0) FROM FlashcardSessionCard fsc
        JOIN FlashcardSession fs ON fsc.sessionId = fs.id
        WHERE fsc.createdBy = :userId
        AND fsc.createdAt >= :startOfMonth
        AND fsc.createdAt < :endOfMonth
        """)
  Long calculateTotalStudyTimeThisMonth(Integer userId, Long startOfMonth, Long endOfMonth);

  @Query("""
        SELECT COALESCE(SUM(fsc.answerTime), 0) FROM FlashcardSessionCard fsc
        JOIN FlashcardSession fs ON fsc.sessionId = fs.id
        WHERE fsc.createdBy = :userId
        AND fsc.createdAt >= :startOfDay
        AND fsc.createdAt < :endOfDay
        """)
  Long calculateStudyTimeToday(Integer userId, Long startOfDay, Long endOfDay);

  @Query(value = """
        SELECT CAST(to_char(to_timestamp(fsc.created_at/1000), 'DD') AS INTEGER) as day, 
               COALESCE(SUM(fsc.answer_time), 0)
        FROM flashcard_session_cards fsc
        JOIN flashcard_sessions fs ON fsc.session_id = fs.id
        WHERE fsc.created_by = :userId
        AND fsc.created_at >= :startOfMonth
        AND fsc.created_at < :endOfMonth
        GROUP BY to_char(to_timestamp(fsc.created_at/1000), 'DD')
        ORDER BY day
        """, nativeQuery = true)
  List<Object[]> getDailyStudyTimeByMonthAndYearPostgres(Integer userId, Long startOfMonth, Long endOfMonth);

  @Query(value = """
        SELECT DAY(FROM_UNIXTIME(fsc.created_at/1000 + 7*3600)) as day, 
               COALESCE(SUM(fsc.answer_time), 0)
        FROM flashcard_session_cards fsc
        JOIN flashcard_sessions fs ON fsc.session_id = fs.id
        WHERE fsc.created_by = :userId
        AND fsc.created_at >= :startOfMonth
        AND fsc.created_at < :endOfMonth
        GROUP BY DAY(FROM_UNIXTIME(fsc.created_at/1000 + 7*3600))
        ORDER BY day
        """, nativeQuery = true)
  List<Object[]> getDailyStudyTimeByMonthAndYearMysql(Integer userId, Long startOfMonth, Long endOfMonth);

  @Query(value = """
            SELECT
                COUNT(DISTINCT CASE WHEN fsc.is_correct = TRUE THEN fsc.flashcard_id END) as correct_count,
                COUNT(DISTINCT CASE WHEN fsc.is_correct = FALSE THEN fsc.flashcard_id END) as incorrect_count
            FROM flashcard_session_cards fsc
            JOIN flashcard_sessions fs ON fsc.session_id = fs.id
            JOIN flashcard_decks fd ON fs.deck_id = fd.id
            WHERE fs.user_id = :userId
            AND (:topicId IS NULL OR fd.topic_id = :topicId)
        """, nativeQuery = true)
  Object[] countAccuracyByTopicId(Integer userId, Integer topicId);

  @Query(value = """
        SELECT new com.olh.vocablearning.dto.response.progress.AccuracyResponse(
          COUNT(DISTINCT CASE WHEN fsc.isCorrect = true THEN fsc.flashcardId END),
          COUNT(DISTINCT CASE WHEN fsc.isCorrect = false THEN fsc.flashcardId END),
          COUNT(DISTINCT CASE WHEN fsc.isCorrect = false THEN fsc.flashcardId END)
        )
        FROM FlashcardSessionCard fsc
        JOIN FlashcardSession fs ON fsc.sessionId = fs.id
        JOIN FlashcardDeck fd ON fs.deckId = fd.id
        WHERE fsc.createdBy = :userId
        AND (:topicId IS NULL OR fd.topicId = :topicId)
        """)
  AccuracyResponse countAccuracyByTopic(Integer userId, Integer topicId);


  /**
   * Thống kê số lượng flashcard đã học theo từng ngày trong tuần (7 ngày)
   */
  @Query(value = "SELECT FROM_UNIXTIME(created_at/1000, '%Y-%m-%d') as day, COUNT(DISTINCT flashcard_id) as value " +
        "FROM flashcard_session_cards " +
        "WHERE created_by = :userId AND created_at BETWEEN :start AND :end " +
        "GROUP BY day ORDER BY day", nativeQuery = true)
  List<Object[]> countLearnedByDayOfWeek(Long start, Long end, Long userId);

  /**
   * Thống kê số lượng flashcard đã học theo từng tuần trong tháng (tối đa 5 tuần)
   */
  @Query(value = "SELECT FLOOR((DAY(FROM_UNIXTIME(created_at/1000)) - 1) / 7) + 1 AS week_in_month, COUNT(DISTINCT flashcard_id) as value " +
        "FROM flashcard_session_cards " +
        "WHERE created_by = :userId AND created_at BETWEEN :start AND :end " +
        "GROUP BY week_in_month ORDER BY week_in_month", nativeQuery = true)
  List<Object[]> countLearnedByWeekOfMonth(Long start, Long end, Long userId);

  /**
   * Thống kê số lượng flashcard đã học theo từng tháng trong năm (12 tháng)
   */
  @Query(value = "SELECT MONTH(FROM_UNIXTIME(created_at/1000)) as month, COUNT(DISTINCT flashcard_id) as value " +
        "FROM flashcard_session_cards " +
        "WHERE created_by = :userId AND created_at BETWEEN :start AND :end " +
        "GROUP BY month ORDER BY month", nativeQuery = true)
  List<Object[]> countLearnedByMonthOfYear(Long start, Long end, Long userId);
}
