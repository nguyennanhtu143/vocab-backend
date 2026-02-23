package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.flashcard.FlashcardSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlashcardSessionRepository extends JpaRepository<FlashcardSession, Integer> {
  List<FlashcardSession> findByUserId(Integer userId);

  List<FlashcardSession> findByUserIdAndDeckId(Integer userId, Integer deckId);

  Optional<FlashcardSession> findByIdAndUserId(Integer id, Integer userId);

  List<FlashcardSession> findByUserIdAndStatus(Integer userId, FlashcardSession.SessionStatus status);

  /**
   * Thống kê số lượng deck đã học theo từng ngày trong tuần (7 ngày)
   */
  @Query(value = "SELECT FROM_UNIXTIME(created_at/1000, '%Y-%m-%d') as day, COUNT(DISTINCT deck_id) as value " +
          "FROM flashcard_sessions " +
          "WHERE user_id = :userId AND created_at BETWEEN :start AND :end  AND status = 'COMPLETED' " +
          "GROUP BY day ORDER BY day", nativeQuery = true)
  List<Object[]> countLearnedDeckByDayOfWeek(Long start, Long end, Long userId);

  /**
   * Thống kê số lượng deck đã học theo từng tuần trong tháng (tối đa 5 tuần)
   */
  @Query(value = "SELECT FLOOR((DAY(FROM_UNIXTIME(created_at/1000)) - 1) / 7) + 1 AS week_in_month, COUNT(DISTINCT deck_id) as value " +
          "FROM flashcard_sessions " +
          "WHERE user_id = :userId AND created_at BETWEEN :start AND :end AND status = 'COMPLETED' " +
          "GROUP BY week_in_month ORDER BY week_in_month", nativeQuery = true)
  List<Object[]> countLearnedDeckByWeekOfMonth(Long start, Long end, Long userId);

  /**
   * Thống kê số lượng deck đã học theo từng tháng trong năm (12 tháng)
   */
  @Query(value = "SELECT MONTH(FROM_UNIXTIME(created_at/1000)) as month, COUNT(DISTINCT deck_id) as value " +
          "FROM flashcard_sessions " +
          "WHERE user_id = :userId AND created_at BETWEEN :start AND :end AND status = 'COMPLETED' " +
          "GROUP BY month ORDER BY month", nativeQuery = true)
  List<Object[]> countLearnedDeckByMonthOfYear(Long start, Long end, Long userId);

  @Query("SELECT COUNT(DISTINCT fs.deckId) FROM FlashcardSession fs " +
         "WHERE fs.userId = :userId " +
         "AND fs.startTime >= :startTime " +
         "AND fs.startTime <= :endTime " +
         "AND fs.status = 'COMPLETED'")
  Long countLearnedDecksForToday(@Param("userId") Long userId,
                                @Param("startTime") Long startTime, 
                                @Param("endTime") Long endTime);
} 