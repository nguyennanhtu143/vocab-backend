package com.olh.vocablearning.dto.exercise.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIGenerateExerciseRequest {
    
    @NotNull(message = "Topic ID không được để trống")
    private Integer topicId;
    
    @NotEmpty(message = "Danh sách từ vựng không được để trống")
    private List<Integer> vocabularyIds;
    
    @NotNull(message = "Trình độ không được để trống")
    private DifficultyLevel difficulty;
    
    @NotNull(message = "Số câu trắc nghiệm không được để trống")
    @Min(value = 1, message = "Số câu trắc nghiệm phải ít nhất 1")
    @Max(value = 20, message = "Số câu trắc nghiệm không được quá 20")
    private Integer multipleChoiceCount;
    
    @NotNull(message = "Số câu điền từ không được để trống")
    @Min(value = 1, message = "Số câu điền từ phải ít nhất 1")
    @Max(value = 20, message = "Số câu điền từ không được quá 20")
    private Integer fillInBlankCount;

    @NotNull(message = "Số câu điền từ không được để trống")
    @Min(value = 1, message = "Số câu sắp xếp phải ít nhất 1")
    @Max(value = 20, message = "Số câu sắp xếp không được quá 20")
    private Integer wordOrderingCount;
    
    public enum DifficultyLevel {
        EASY("Dễ (tương đương TOEIC 200-350)"),
        MEDIUM("Trung bình (TOEIC 400-600)"),
        HARD("Khó (TOEIC 650-900)");
        
        private final String description;
        
        DifficultyLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public Integer getTotalQuestions() {
        return multipleChoiceCount + fillInBlankCount + wordOrderingCount;
    }
} 