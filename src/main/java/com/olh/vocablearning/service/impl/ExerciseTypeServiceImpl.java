package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.repository.ExerciseTypeRepository;
import com.olh.vocablearning.service.ExerciseTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExerciseTypeServiceImpl implements ExerciseTypeService {
    private final ExerciseTypeRepository exerciseTypeRepository;
} 