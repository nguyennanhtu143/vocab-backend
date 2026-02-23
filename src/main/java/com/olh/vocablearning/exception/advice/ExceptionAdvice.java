package com.olh.vocablearning.exception.advice;


import com.olh.vocablearning.dto.common.ErrorDTO;
import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.exception.base.BaseException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.Optional;


@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class ExceptionAdvice {
  private static final String DEFAULT_VALIDATION_MESSAGE = "Lỗi đầu vào";

  @ExceptionHandler(Exception.class)
  @ResponseBody
  public ResponseEntity<GeneralResponse<ErrorDTO>> handleException(Exception exception) {
    return switch (exception) {
      case AuthenticationException authenticationException -> handleAuthenticationException(authenticationException);

      case BaseException baseException -> handleBaseException(baseException);

      case ConstraintViolationException constraintViolationException ->
            handleConstraintViolationExceptions(constraintViolationException);

      case MethodArgumentNotValidException methodArgumentNotValidException ->
            handleValidationExceptions(methodArgumentNotValidException);

      case HandlerMethodValidationException handlerMethodValidationException ->
            handleHandlerMethodValidationException(handlerMethodValidationException);

      default -> handleInternalServerErrorException(exception);
    };
  }


  public ResponseEntity<GeneralResponse<ErrorDTO>> handleAuthenticationException(Exception exception) {
    log.error("(handleAuthenticationException) error: {}", exception.getLocalizedMessage());

    return ResponseEntity
          .status(HttpStatus.UNAUTHORIZED)
          .body(
                getError(
                      HttpStatus.UNAUTHORIZED.value(),
                      HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                      null
                )
          );
  }

  public ResponseEntity<GeneralResponse<ErrorDTO>> handleInternalServerErrorException(Exception exception) {
    log.error("(handleInternalServerErrorException) error: {}", exception.getLocalizedMessage());

    return ResponseEntity
          .status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(
                getError(
                      HttpStatus.INTERNAL_SERVER_ERROR.value(),
                      HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                      null
                )
          );
  }

  public ResponseEntity<GeneralResponse<ErrorDTO>> handleHandlerMethodValidationException(
        HandlerMethodValidationException exception
  ) {
    log.error("(handleHandlerMethodValidationException) exception: {}", exception.getMessage());

    return ResponseEntity
          .status(HttpStatus.BAD_REQUEST)
          .body(getError(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null));
  }

  public ResponseEntity<GeneralResponse<ErrorDTO>> handleBaseException(
        BaseException ex
  ) {
    return ResponseEntity
          .status(ex.getStatus())
          .body(getError(ex.getStatus(), ex.getCode(), null));
  }

  public ResponseEntity<GeneralResponse<ErrorDTO>> handleConstraintViolationExceptions(
        ConstraintViolationException exception
  ) {
    log.error("(handleConstraintViolationExceptions) exception: {}", exception.getMessage());

    String errorMessage = exception.getConstraintViolations().stream()
          .map(ConstraintViolation::getMessage)
          .findFirst()
          .orElse(exception.getMessage());

    log.error("(handleConstraintViolationExceptions) {}", errorMessage);
    return ResponseEntity
          .status(HttpStatus.BAD_REQUEST)
          .body(getError(HttpStatus.BAD_REQUEST.value(), errorMessage, null));
  }

  public ResponseEntity<GeneralResponse<ErrorDTO>> handleValidationExceptions(
        MethodArgumentNotValidException exception
  ) {
    log.error("(handleValidationExceptions) exception: {}", exception.getMessage());

    String errorMessage = exception.getBindingResult().getFieldErrors().stream()
          .map(error -> Optional.ofNullable(error.getDefaultMessage()).orElse(DEFAULT_VALIDATION_MESSAGE))
          .findFirst()
          .orElse(exception.getMessage());


    log.error("(handleValidationExceptions) {}", errorMessage);

    return ResponseEntity
          .status(HttpStatus.BAD_REQUEST)
          .body(getError(HttpStatus.BAD_REQUEST.value(), errorMessage, null));
  }

  private GeneralResponse<ErrorDTO> getError(int status, String code, Object detail) {
    return GeneralResponse.of(
          status,
          HttpStatus.valueOf(status).getReasonPhrase(),
          ErrorDTO.of(code, detail)
    );
  }
}
