package com.olh.vocablearning.service;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    /**
     * Upload file to storage
     * @param file The file to upload
     * @param bucketName The bucket name
     * @param directory The directory path
     * @return The URL of uploaded file
     */
    String uploadFile(MultipartFile file, String bucketName, String directory);

    /**
     * Delete file from storage
     * @param bucketName The bucket name
     * @param filePath The file path to delete
     */
    void deleteFile(String bucketName, String filePath);

    /**
     * Get public URL of a file
     * @param bucketName The bucket name
     * @param filePath The file path
     * @return The public URL
     */
    String getPublicUrl(String bucketName, String filePath);
} 