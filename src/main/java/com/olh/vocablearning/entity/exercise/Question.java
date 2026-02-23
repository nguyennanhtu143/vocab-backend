package com.olh.vocablearning.entity.exercise;

import com.olh.vocablearning.constants.DifficultEnum;
import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
public class Question extends BaseEntityWithUpdater<Integer> {
    @Column(name = "exercise_id")
    private Integer exerciseId;
    
    @Column(name = "question_text")
    private String questionText;
    
    @Column(name = "question_type")
    private String questionType;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "audio_url")
    private String audioUrl;
    
    private String explanation;
    
    @Column(name = "vocabulary_id")
    private Long vocabularyId;

    @Column(name = "difficulty")
    @Convert(converter = DifficultEnum.Converter.class)
    private DifficultEnum difficulty;
    
    @Column(name = "order_index")
    private Integer orderIndex;

    @Column(name = "words")
    private String words;
} 