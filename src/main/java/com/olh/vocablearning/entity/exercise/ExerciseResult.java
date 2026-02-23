package com.olh.vocablearning.entity.exercise;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercise_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseResult extends BaseEntityWithUpdater<Integer> {
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "exercise_id")
    private Integer exerciseId;

    private Integer score;
    private Integer duration;

    @Column(name = "completion_status")
    private String completionStatus;

    public enum CompletionStatus {
        STARTED, COMPLETED, ABANDONED
    }
}