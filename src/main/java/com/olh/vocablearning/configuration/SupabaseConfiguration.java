package com.olh.vocablearning.configuration;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@Slf4j
@Getter
public class SupabaseConfiguration {

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.anon-key}")
    private String supabaseAnonKey;

    @Value("${supabase.jwt-secret}")
    private String supabaseJwtSecret;

    @Value("${supabase.storage.buckets.image-files}")
    private String imagesBucket;

    @Value("${supabase.storage.buckets.audio-files}")
    private String audiosBucket;

    @Bean("supabaseWebClient")
    public WebClient supabaseWebClient() {
        log.info("Initializing Supabase WebClient with URL: {}", supabaseUrl);
        
        // Sử dụng service role key để có quyền authenticated
        return WebClient.builder()
                .baseUrl(supabaseUrl)
                .defaultHeader("apikey", supabaseJwtSecret)
                .defaultHeader("Authorization", "Bearer " + supabaseJwtSecret)
                .build();
    }

    @Bean("imagesBucketName")
    public String imagesBucketName() {
        return imagesBucket;
    }

    @Bean("audiosBucketName")
    public String audiosBucketName() {
        return audiosBucket;
    }
} 