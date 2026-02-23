package com.olh.vocablearning.security.error.handler;

import com.olh.vocablearning.dto.common.GeneralResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static com.olh.vocablearning.utils.MapperUtils.getMapper;


@Component
@Slf4j
public class CustomerAuthorizationErrorHandler implements AccessDeniedHandler {
  @Override
  public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException accessDeniedException
  ) throws IOException {
    log.error("=== Start handle access denied.");

    final var generalResponse = GeneralResponse.of(HttpStatus.FORBIDDEN.value(), "Forbidden.");

    response.setStatus(HttpStatus.FORBIDDEN.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    getMapper().writeValue(response.getWriter(), generalResponse);
  }
}
