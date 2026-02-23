package com.olh.vocablearning.repository.mocktest;

import com.olh.vocablearning.dto.response.mocktest.MockTestHistoryResponse;
import com.olh.vocablearning.entity.mocktest.TestSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TestSessionRepository extends JpaRepository<TestSession, Integer> {

  List<TestSession> findByUserIdAndStatus(Long userId, TestSession.Status status);

  Optional<TestSession> findByIdAndUserId(Integer id, Integer userId);

  @Query("""
        SELECT new com.olh.vocablearning.dto.response.mocktest.MockTestHistoryResponse(
            ts.id,
            ts.selectedDifficulty,
            ts.totalQuestions,
            COALESCE((SELECT COUNT(tsa) FROM TestSessionAnswer tsa WHERE tsa.testSessionId = ts.id AND tsa.isCorrect = true), 0L),
            COALESCE((SELECT AVG(CASE WHEN tsa.isCorrect = true THEN 100.0 ELSE 0.0 END) FROM TestSessionAnswer tsa WHERE tsa.testSessionId = ts.id), 0.0),
            CASE WHEN ts.endTime IS NOT NULL AND ts.startTime IS NOT NULL 
                 THEN CAST(FUNCTION('TIMESTAMPDIFF', SECOND, ts.startTime, ts.endTime) AS long)
                 ELSE CAST(NULL AS long) END,
            CAST(ts.status AS string),
            ts.startTime,
            ts.endTime,
            ts.createdAt
        )
        FROM TestSession ts
        WHERE ts.userId = :userId
        ORDER BY ts.createdAt DESC
        """)
  Page<MockTestHistoryResponse> findHistoryByUserId(@Param("userId") Integer userId, Pageable pageable);

  @Query("SELECT COUNT(ts) FROM TestSession ts WHERE ts.userId = :userId AND ts.status = :status")
  Long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") TestSession.Status status);

  @Query("""
       SELECT COUNT(ts) FROM TestSession ts 
       WHERE ts.userId = :userId 
       AND ts.status = 'COMPLETED' 
       AND ts.createdAt >= :startDate 
       AND ts.createdAt < :endDate
        """)
  Long countCompletedTestsByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
  );

  @Query(value = """
        SELECT 
            (SUM(CASE WHEN tsa.is_correct = true THEN 1 ELSE 0 END) * 1.0 / SUM(ts.total_questions)) * 100.0
        FROM test_sessions ts
        LEFT JOIN test_session_answers tsa ON ts.id = tsa.test_session_id
        WHERE ts.user_id = :userId AND ts.status = 'COMPLETED'
        """, nativeQuery = true)
  Double getAverageAccuracyByUserId(@Param("userId") Long userId);

  /**
   * Đếm số bài kiểm tra đã hoàn thành của user
   */
  @Query("""
        SELECT COUNT(ts) FROM TestSession ts 
        WHERE ts.userId = :userId AND ts.status = 'COMPLETED'
        """)
  Long countCompletedTestsByUserId(@Param("userId") Integer userId);

  /**
   * Tính thời gian trung bình hoàn thành bài kiểm tra (tính theo giây)
   */
  @Query(value = """
        SELECT AVG(TIMESTAMPDIFF(SECOND, start_time, end_time))
        FROM test_sessions 
        WHERE user_id = :userId 
        AND status = 'COMPLETED' 
        AND start_time IS NOT NULL 
        AND end_time IS NOT NULL
        """, nativeQuery = true)
  Double getAverageCompletionTimeByUserId(@Param("userId") Integer userId);

  /**
   * Lấy trung bình số câu đúng của mỗi bài test
   * Ví dụ: Test 1 đúng 4/15, Test 2 đúng 6/15 -> Trung bình = (4+6)/2 = 5 câu
   */
  @Query(value = """
        SELECT AVG(correct_count)
        FROM (
            SELECT COUNT(CASE WHEN tsa.is_correct = true THEN 1 END) as correct_count
            FROM test_sessions ts
            LEFT JOIN test_session_answers tsa ON ts.id = tsa.test_session_id
            WHERE ts.user_id = :userId AND ts.status = 'COMPLETED'
            GROUP BY ts.id
        ) as test_scores
        """, nativeQuery = true)
  Double getAverageCorrectAnswersPerTest(@Param("userId") Integer userId);
} 