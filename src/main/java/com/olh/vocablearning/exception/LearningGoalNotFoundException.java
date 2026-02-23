package com.olh.vocablearning.exception;

public class LearningGoalNotFoundException extends RuntimeException {
    public LearningGoalNotFoundException(Long id) {
        super("Learning goal not found with id: " + id);
    }

    public LearningGoalNotFoundException(String message) {
        super(message);
    }
} 