package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.repository.UserAnswerRepository;
import com.olh.vocablearning.service.UserAnswerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserAnswerServiceImpl implements UserAnswerService {
    private final UserAnswerRepository userAnswerRepository;
}