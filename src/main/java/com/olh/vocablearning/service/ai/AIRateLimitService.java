package com.olh.vocablearning.service.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class AIRateLimitService {
    
    // Gemini Free Tier: 15 requests per minute
    private static final int MAX_REQUESTS_PER_MINUTE = 15;
    private static final int MAX_REQUESTS_PER_DAY = 1500;
    
    private final ConcurrentLinkedQueue<LocalDateTime> requestTimes = new ConcurrentLinkedQueue<>();
    private final AtomicInteger dailyRequestCount = new AtomicInteger(0);
    private LocalDateTime lastResetDate = LocalDateTime.now().truncatedTo(ChronoUnit.DAYS);
    
    /**
     * Kiểm tra xem có thể thực hiện request hay không
     * @return true nếu có thể thực hiện request
     */
    public boolean canMakeRequest() {
        cleanupOldRequests();
        resetDailyCountIfNeeded();
        
        boolean withinMinuteLimit = requestTimes.size() < MAX_REQUESTS_PER_MINUTE;
        boolean withinDailyLimit = dailyRequestCount.get() < MAX_REQUESTS_PER_DAY;
        
        log.debug("Rate limit check - Minute: {}/{}, Daily: {}/{}", 
                requestTimes.size(), MAX_REQUESTS_PER_MINUTE,
                dailyRequestCount.get(), MAX_REQUESTS_PER_DAY);
        
        return withinMinuteLimit && withinDailyLimit;
    }
    
    /**
     * Ghi nhận một request mới
     */
    public void recordRequest() {
        LocalDateTime now = LocalDateTime.now();
        requestTimes.offer(now);
        dailyRequestCount.incrementAndGet();
        
        log.info("AI API request recorded. Current minute usage: {}/{}, Daily usage: {}/{}", 
                requestTimes.size(), MAX_REQUESTS_PER_MINUTE,
                dailyRequestCount.get(), MAX_REQUESTS_PER_DAY);
    }
    
    /**
     * Tính toán thời gian cần chờ để có thể thực hiện request tiếp theo
     * @return số giây cần chờ
     */
    public long getWaitTimeSeconds() {
        if (dailyRequestCount.get() >= MAX_REQUESTS_PER_DAY) {
            // Chờ đến ngày mai
            LocalDateTime tomorrow = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.DAYS);
            return ChronoUnit.SECONDS.between(LocalDateTime.now(), tomorrow);
        }
        
        if (requestTimes.size() >= MAX_REQUESTS_PER_MINUTE) {
            // Chờ đến khi request cũ nhất hết hiệu lực (1 phút)
            LocalDateTime oldestRequest = requestTimes.peek();
            if (oldestRequest != null) {
                LocalDateTime oneMinuteLater = oldestRequest.plusMinutes(1);
                return Math.max(0, ChronoUnit.SECONDS.between(LocalDateTime.now(), oneMinuteLater));
            }
        }
        
        return 0;
    }
    
    /**
     * Chờ đến khi có thể thực hiện request
     */
    public void waitIfNeeded() throws InterruptedException {
        while (!canMakeRequest()) {
            long waitSeconds = getWaitTimeSeconds();
            if (waitSeconds > 0) {
                log.warn("Rate limit exceeded. Waiting {} seconds before next AI request...", waitSeconds);
                Thread.sleep(Math.min(waitSeconds * 1000, 60000)); // Tối đa chờ 1 phút
            } else {
                Thread.sleep(1000); // Chờ 1 giây và kiểm tra lại
            }
        }
    }
    
    /**
     * Lấy thông tin rate limit hiện tại
     */
    public RateLimitInfo getCurrentLimits() {
        cleanupOldRequests();
        resetDailyCountIfNeeded();
        
        return RateLimitInfo.builder()
                .requestsInCurrentMinute(requestTimes.size())
                .maxRequestsPerMinute(MAX_REQUESTS_PER_MINUTE)
                .requestsInCurrentDay(dailyRequestCount.get())
                .maxRequestsPerDay(MAX_REQUESTS_PER_DAY)
                .canMakeRequest(canMakeRequest())
                .waitTimeSeconds(getWaitTimeSeconds())
                .build();
    }
    
    private void cleanupOldRequests() {
        LocalDateTime oneMinuteAgo = LocalDateTime.now().minusMinutes(1);
        requestTimes.removeIf(requestTime -> requestTime.isBefore(oneMinuteAgo));
    }
    
    private void resetDailyCountIfNeeded() {
        LocalDateTime today = LocalDateTime.now().truncatedTo(ChronoUnit.DAYS);
        if (today.isAfter(lastResetDate)) {
            dailyRequestCount.set(0);
            lastResetDate = today;
            log.info("Daily request count reset for new day");
        }
    }
    
    public static class RateLimitInfo {
        public final int requestsInCurrentMinute;
        public final int maxRequestsPerMinute;
        public final int requestsInCurrentDay;
        public final int maxRequestsPerDay;
        public final boolean canMakeRequest;
        public final long waitTimeSeconds;
        
        private RateLimitInfo(int requestsInCurrentMinute, int maxRequestsPerMinute,
                             int requestsInCurrentDay, int maxRequestsPerDay,
                             boolean canMakeRequest, long waitTimeSeconds) {
            this.requestsInCurrentMinute = requestsInCurrentMinute;
            this.maxRequestsPerMinute = maxRequestsPerMinute;
            this.requestsInCurrentDay = requestsInCurrentDay;
            this.maxRequestsPerDay = maxRequestsPerDay;
            this.canMakeRequest = canMakeRequest;
            this.waitTimeSeconds = waitTimeSeconds;
        }
        
        public static Builder builder() {
            return new Builder();
        }
        
        public static class Builder {
            private int requestsInCurrentMinute;
            private int maxRequestsPerMinute;
            private int requestsInCurrentDay;
            private int maxRequestsPerDay;
            private boolean canMakeRequest;
            private long waitTimeSeconds;
            
            public Builder requestsInCurrentMinute(int requestsInCurrentMinute) {
                this.requestsInCurrentMinute = requestsInCurrentMinute;
                return this;
            }
            
            public Builder maxRequestsPerMinute(int maxRequestsPerMinute) {
                this.maxRequestsPerMinute = maxRequestsPerMinute;
                return this;
            }
            
            public Builder requestsInCurrentDay(int requestsInCurrentDay) {
                this.requestsInCurrentDay = requestsInCurrentDay;
                return this;
            }
            
            public Builder maxRequestsPerDay(int maxRequestsPerDay) {
                this.maxRequestsPerDay = maxRequestsPerDay;
                return this;
            }
            
            public Builder canMakeRequest(boolean canMakeRequest) {
                this.canMakeRequest = canMakeRequest;
                return this;
            }
            
            public Builder waitTimeSeconds(long waitTimeSeconds) {
                this.waitTimeSeconds = waitTimeSeconds;
                return this;
            }
            
            public RateLimitInfo build() {
                return new RateLimitInfo(requestsInCurrentMinute, maxRequestsPerMinute,
                        requestsInCurrentDay, maxRequestsPerDay, canMakeRequest, waitTimeSeconds);
            }
        }
    }
} 