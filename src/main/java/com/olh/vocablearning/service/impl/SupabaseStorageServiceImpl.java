package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.configuration.SupabaseConfiguration;
import com.olh.vocablearning.service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupabaseStorageServiceImpl implements StorageService {

    @Qualifier("supabaseWebClient")
    private final WebClient supabaseWebClient;
    private final SupabaseConfiguration supabaseConfiguration;

    @Override
    public String uploadFile(MultipartFile file, String bucketName, String directory) {
        try {
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? 
                originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String filename = UUID.randomUUID().toString() + extension;
            String filePath = directory + "/" + filename;

            log.info("Uploading file to Supabase: bucket={}, path={}", bucketName, filePath);

            // Upload to Supabase Storage using binary data
            String response = supabaseWebClient
                    .post()
                    .uri("/storage/v1/object/" + bucketName + "/" + filePath)
                    .contentType(file.getContentType() != null ? 
                        MediaType.parseMediaType(file.getContentType()) : 
                        MediaType.APPLICATION_OCTET_STREAM)
                    .bodyValue(file.getBytes())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            log.info("Upload response: {}", response);

            // Return public URL
            return getPublicUrl(bucketName, filePath);

        } catch (IOException e) {
            log.error("Error uploading file to Supabase Storage", e);
            throw new RuntimeException("Could not upload file to Supabase Storage", e);
        } catch (Exception e) {
            log.error("Unexpected error during file upload", e);
            throw new RuntimeException("Could not upload file to Supabase Storage", e);
        }
    }

    @Override
    public void deleteFile(String bucketName, String filePath) {
        try {
            log.info("Deleting file from Supabase: bucket={}, path={}", bucketName, filePath);

            String response = supabaseWebClient
                    .delete()
                    .uri("/storage/v1/object/" + bucketName + "/" + filePath)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            log.info("Delete response: {}", response);

        } catch (Exception e) {
            log.error("Error deleting file from Supabase Storage: bucket={}, path={}", bucketName, filePath, e);
            // Don't throw exception for delete operations to avoid breaking the flow
        }
    }

    @Override
    public String getPublicUrl(String bucketName, String filePath) {
        // Supabase public URL format: {base_url}/storage/v1/object/public/{bucket}/{path}
        String publicUrl = supabaseConfiguration.getSupabaseUrl() + 
                          "/storage/v1/object/public/" + bucketName + "/" + filePath;
        
        log.debug("Generated public URL: {}", publicUrl);
        return publicUrl;
    }
} 