package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.UserCreateRequest;
import com.olh.vocablearning.dto.request.authenticate.LoginRequest;
import com.olh.vocablearning.dto.request.authenticate.RefreshTokenRequest;
import com.olh.vocablearning.dto.response.UserResponse;
import com.olh.vocablearning.dto.response.authenticate.LoginResponse;

public interface AuthenticateFacadeService {
  LoginResponse authenticate(LoginRequest request, String deviceType);

  LoginResponse refreshToken(RefreshTokenRequest request);

  void logout();

  UserResponse register(UserCreateRequest request);
} 