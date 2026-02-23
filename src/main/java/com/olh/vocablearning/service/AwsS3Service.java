package com.olh.vocablearning.service;

import org.springframework.web.multipart.MultipartFile;

public interface AwsS3Service {
    String uploadFile(MultipartFile file, String directory);

    void deleteFile(String directory);
} 