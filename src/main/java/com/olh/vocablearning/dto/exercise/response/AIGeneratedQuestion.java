package com.olh.vocablearning.dto.exercise.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AIGeneratedQuestion {
    
    private QuestionType type;
    private String content;
    private List<String> options; // Chỉ dành cho trắc nghiệm
    private List<String> words; // Danh sách từ cần sắp xếp (cho WORD_ORDERING)
    private String correctAnswer;
    private String explanation;
    
    public enum QuestionType {
        MULTIPLE_CHOICE("Trắc nghiệm 4 đáp án"),
        FILL_IN_BLANK("Điền từ vào ô trống"),
        WORD_ORDERING("Sắp xếp từ thành câu");
        
        private final String displayName;
        
        QuestionType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
} 