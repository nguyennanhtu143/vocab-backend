package com.olh.vocablearning.utils;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static com.olh.vocablearning.constants.CommonConstants.DEFAULT_USER_ID_IN_INT;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@Slf4j
public class AuthUtils {
  public static Integer getCurrentUserId() {
    try {
      Authentication authenticate = SecurityContextHolder.getContext().getAuthentication();
      return Integer.parseInt(String.valueOf( authenticate.getPrincipal()));
    } catch (Exception e) {
      log.error("Exception e :{}", e.getMessage());
      return DEFAULT_USER_ID_IN_INT;
    }
  }
}
