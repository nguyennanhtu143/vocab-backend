package com.olh.vocablearning.entity.exercise;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercise_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseType extends BaseEntityWithUpdater<Integer> {
    private String name;
    private String description;
    
    @Column(name = "toeic_part")
    private Integer toeicPart;
} 