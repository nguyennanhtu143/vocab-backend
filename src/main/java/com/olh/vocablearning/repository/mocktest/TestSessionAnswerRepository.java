package com.olh.vocablearning.repository.mocktest;

import com.olh.vocablearning.entity.mocktest.TestSessionAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestSessionAnswerRepository extends JpaRepository<TestSessionAnswer, Integer> {
    
    List<TestSessionAnswer> findByTestSessionId(Integer testSessionId);
    
    List<TestSessionAnswer> findByTestSessionIdOrderByCreatedAt(Long testSessionId);
    
    @Query("""
        SELECT tsa FROM TestSessionAnswer tsa 
        WHERE tsa.testSessionId = :testSessionId 
        AND tsa.questionType = :questionType
        """)
    List<TestSessionAnswer> findByTestSessionIdAndQuestionType(
        @Param("testSessionId") Long testSessionId, 
        @Param("questionType") TestSessionAnswer.QuestionType questionType
    );
    
    @Query("""
        SELECT COUNT(tsa) FROM TestSessionAnswer tsa 
        WHERE tsa.testSessionId = :testSessionId 
        AND tsa.isCorrect = :isCorrect
        """)
    Long countByTestSessionIdAndIsCorrect(
        @Param("testSessionId") Long testSessionId, 
        @Param("isCorrect") Boolean isCorrect
    );
    
    @Query("""
        SELECT COUNT(tsa) FROM TestSessionAnswer tsa 
        WHERE tsa.testSessionId = :testSessionId 
        AND tsa.questionType = :questionType 
        AND tsa.isCorrect = :isCorrect
        """)
    Long countByTestSessionIdAndQuestionTypeAndIsCorrect(
        @Param("testSessionId") Long testSessionId,
        @Param("questionType") TestSessionAnswer.QuestionType questionType,
        @Param("isCorrect") Boolean isCorrect
    );
    
    @Query("""
        SELECT AVG(tsa.answerTime) FROM TestSessionAnswer tsa 
        WHERE tsa.testSessionId = :testSessionId 
        AND tsa.answerTime IS NOT NULL
        """)
    Double getAverageAnswerTimeByTestSessionId(@Param("testSessionId") Long testSessionId);
    
    void deleteByTestSessionId(Long testSessionId);
} 