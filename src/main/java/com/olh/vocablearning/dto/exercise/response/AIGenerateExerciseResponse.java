package com.olh.vocablearning.dto.exercise.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIGenerateExerciseResponse {
    
    private String title;
    private String description;
    private Integer topicId;
    private Integer levelId;
    private Integer exerciseTypeId;
    private String topicName;
    private Integer totalQuestions;
    private Integer multipleChoiceCount;
    private Integer fillInBlankCount;
    private Integer wordOrderingCount;
    private String difficulty;
    private List<AIGeneratedQuestion> questions;
    private LocalDateTime generatedAt;
    private List<String> vocabularyWords; // Để hiển thị từ vựng đã sử dụng
} 