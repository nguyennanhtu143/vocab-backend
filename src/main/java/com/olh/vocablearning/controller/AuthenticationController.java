package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.UserCreateRequest;
import com.olh.vocablearning.dto.request.authenticate.LoginRequest;
import com.olh.vocablearning.dto.request.authenticate.RefreshTokenRequest;
import com.olh.vocablearning.dto.response.UserResponse;
import com.olh.vocablearning.dto.response.authenticate.LoginResponse;
import com.olh.vocablearning.facade.AuthenticateFacadeService;
import com.olh.vocablearning.utils.DeviceUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {
  private final AuthenticateFacadeService authenticateFacadeService;

  @PostMapping("/login")
  public GeneralResponse<LoginResponse> login(
        @RequestBody @Valid LoginRequest request,
        HttpServletRequest httpRequest
  ) {
    log.info("=== Start login");
    log.debug("(login) request: {}", request);

    // Lấy deviceType từ User-Agent
    String deviceType = DeviceUtils.getDeviceType(httpRequest);
    log.debug("(login) deviceType: {}", deviceType);

    return GeneralResponse.ofSuccess(SUCCESS, authenticateFacadeService.authenticate(request, deviceType));
  }

  @PostMapping("/logout")
  public GeneralResponse<Void> logout() {
    log.info("=== Start logout");
    log.debug("(logout)");

    authenticateFacadeService.logout();

    return GeneralResponse.ofSuccess(SUCCESS);
  }

  @PostMapping("/refresh")
  public GeneralResponse<LoginResponse> refresh(
        @RequestBody @Valid RefreshTokenRequest request
  ) {
    log.info("=== Start refresh token");
    log.debug("(refresh) request: {}", request);

    return GeneralResponse.ofSuccess(SUCCESS, authenticateFacadeService.refreshToken(request));
  }

  @PostMapping("/register")
  public GeneralResponse<UserResponse> register(
        @RequestBody @Valid UserCreateRequest request
  ) {
    log.info("=== Start register");
    log.debug("(register)");

    return GeneralResponse.ofSuccess(SUCCESS, authenticateFacadeService.register(request));
  }
}
