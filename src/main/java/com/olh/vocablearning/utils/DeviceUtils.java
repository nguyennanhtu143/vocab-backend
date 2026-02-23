package com.olh.vocablearning.utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeviceUtils {
    public static String getDeviceType(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            log.debug("User-Agent is null, defaulting to WEB");
            return "WEB"; // Mặc định là WEB nếu không có User-Agent
        }
        
        log.debug("User-Agent: {}", userAgent);
        
        // Kiểm tra nếu là thiết bị di động
        if (userAgent.matches(".*Mobile.*|.*Android.*|.*iPhone.*|.*iPad.*|.*Windows Phone.*")) {
            log.debug("Device type detected: APP");
            return "APP";
        }
        
        // Mặc định là WEB
        log.debug("Device type detected: WEB");
        return "WEB";
    }
} 