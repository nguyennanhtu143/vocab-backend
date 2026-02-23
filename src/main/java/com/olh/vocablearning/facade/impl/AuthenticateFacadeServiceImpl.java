package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.configuration.PropertiesConfiguration;
import com.olh.vocablearning.constants.TokenType;
import com.olh.vocablearning.dto.request.UserCreateRequest;
import com.olh.vocablearning.dto.request.authenticate.CreateTokenRequest;
import com.olh.vocablearning.dto.request.authenticate.LoginRequest;
import com.olh.vocablearning.dto.request.authenticate.RefreshTokenRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSettingsRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardReviewConfigRequest;
import com.olh.vocablearning.dto.response.UserResponse;
import com.olh.vocablearning.dto.response.authenticate.LoginResponse;
import com.olh.vocablearning.entity.User;
import com.olh.vocablearning.exception.auth.PasswordIncorrectException;
import com.olh.vocablearning.exception.base.UnauthorizedException;
import com.olh.vocablearning.exception.token.TokenInvalidException;
import com.olh.vocablearning.exception.user.UserNotActiveException;
import com.olh.vocablearning.facade.AuthenticateFacadeService;
import com.olh.vocablearning.service.FlashcardSettingsService;
import com.olh.vocablearning.service.FlashcardReviewConfigService;
import com.olh.vocablearning.service.UserService;
import com.olh.vocablearning.service.authenticate.TokenService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.olh.vocablearning.constants.CommonConstants.FlashcardConstant.defaultSetting;
import static com.olh.vocablearning.constants.CommonConstants.FlashcardReviewConstant.defaultReviewConfig;
import static com.olh.vocablearning.constants.TokenType.ACCESS_TOKEN;
import static com.olh.vocablearning.constants.TokenType.REFRESH_TOKEN;
import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;
import static com.olh.vocablearning.utils.PasswordEncoderUtils.getPasswordEncoder;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticateFacadeServiceImpl implements AuthenticateFacadeService {
  private final UserService userService;
  private final RedisTemplate<String, String> redisTemplate;
  private final TokenService tokenService;
  private final FlashcardSettingsService flashcardSettingsService;
  private final FlashcardReviewConfigService flashcardReviewConfigService;
  private final PropertiesConfiguration propertiesConfiguration;

  @Override
  public LoginResponse authenticate(LoginRequest request, String deviceType) {
    log.info("=== Start authenticate user: {}", request);
    log.debug("(authenticate) deviceType: {}", deviceType);

    var user = userService.findByUsername(request.getUsername());

    if (!user.getIsActive()) {
      log.error("UserNotActiveException");
      throw new UserNotActiveException();
    }

    this.equalPassword(request.getPassword(), user.getPasswordHash());
    user.setLastLogin(System.currentTimeMillis());
    var tokenData = buildTokenData(user, deviceType);

    final var accessToken = createToken(user.getId(), tokenData, ACCESS_TOKEN, deviceType);
    final var refreshToken = createToken(user.getId(), tokenData, REFRESH_TOKEN, deviceType);

    return new LoginResponse(
          user.getId(),
          accessToken,
          refreshToken,
          propertiesConfiguration.getAccessTokenTtl(),
          propertiesConfiguration.getRefreshTokenTtl()
    );
  }

  @Override
  public LoginResponse refreshToken(RefreshTokenRequest request) {
    log.info("=== Start refresh token with request: {}", request);

    final var refreshTokenRequest = request.getRefreshToken();

    if (Objects.isNull(refreshTokenRequest) || refreshTokenRequest.isBlank()) {
      log.error("Refresh token is null or blank");
      throw new TokenInvalidException();
    }

    final var userId = Long.parseLong(tokenService.getTokenSubject(refreshTokenRequest, REFRESH_TOKEN));
    final var user = userService.getEntity(userId);

    // Lấy deviceType từ token
    final var deviceType = tokenService.getTokenClaim(refreshTokenRequest, "device_type", String.class);
    log.debug("(refreshToken) deviceType: {}", deviceType);

    final var refreshTokenRefreshKey = this.createTokenRedisKey(userId, REFRESH_TOKEN, deviceType);
    final var refreshTokenOnRedis = redisTemplate.opsForValue().get(refreshTokenRefreshKey);

    if (!Objects.equals(refreshTokenOnRedis, refreshTokenRequest)) {
      log.error("Refresh token is invalid");
      throw new TokenInvalidException();
    }

    final var tokenData = buildTokenData(user, deviceType);

    final var accessToken = createToken(user.getId(), tokenData, ACCESS_TOKEN, deviceType);
    final var refreshToken = createToken(user.getId(), tokenData, REFRESH_TOKEN, deviceType);

    return new LoginResponse(
          user.getId(),
          accessToken,
          refreshToken,
          propertiesConfiguration.getAccessTokenTtl(),
          propertiesConfiguration.getRefreshTokenTtl()
    );
  }

  @Override
  public void logout() {
    Long userId = Long.valueOf(getCurrentUserId());
    if (userId == -1) {
      throw new UnauthorizedException();
    }
    log.info("=== Start logout with userId: {}", userId);

    // Lấy deviceType từ token hiện tại
    String deviceType = "WEB"; // Mặc định là WEB
    try {
      String token = SecurityContextHolder.getContext().getAuthentication().getCredentials().toString();
      deviceType = tokenService.getTokenClaim(token, "device_type", String.class);
    } catch (Exception e) {
      log.warn("Could not get device type from token, using default: WEB", e);
    }

    log.debug("(logout) deviceType: {}", deviceType);

    redisTemplate.delete(createTokenRedisKey(userId, ACCESS_TOKEN, deviceType));
    redisTemplate.delete(createTokenRedisKey(userId, REFRESH_TOKEN, deviceType));
    SecurityContextHolder.clearContext();
  }

  @Override
  @Transactional
  public UserResponse register(UserCreateRequest request) {
    log.info("===> Start register");
    log.debug("(register)");

    UserResponse response = userService.create(request);

    // Create default flashcard settings
    CreateFlashcardSettingsRequest settingsDefaultRequest = defaultSetting;
    settingsDefaultRequest.setUserId(Math.toIntExact(response.getId()));
    flashcardSettingsService.create(settingsDefaultRequest);

    // Create default review config
    CreateFlashcardReviewConfigRequest reviewConfigRequest = defaultReviewConfig;
    reviewConfigRequest.setUserId(Math.toIntExact(response.getId()));
    flashcardReviewConfigService.create(reviewConfigRequest);

    return response;
  }

  private Map<String, String> buildTokenData(User user, String deviceType) {
    final var tokenData = new HashMap<String, String>();
    tokenData.put("username", user.getUsername());
    tokenData.put("full_name", user.getFullName());
    tokenData.put("user_id", String.valueOf(user.getId()));
    tokenData.put("role", user.getRole().name());
    tokenData.put("device_type", deviceType); // Thêm deviceType vào payload

    return tokenData;
  }

  private String createToken(Long subject, Map<String, String> data, TokenType tokenType, String deviceType) {
    log.debug("=== Start create token for subject: {}", subject);
    log.debug("(createToken) deviceType: {}", deviceType);

    Long expired = null;
    if (Objects.equals(tokenType, ACCESS_TOKEN)) {
      expired = propertiesConfiguration.getAccessTokenTtl();
    } else if (Objects.equals(tokenType, REFRESH_TOKEN)) {
      expired = propertiesConfiguration.getRefreshTokenTtl();
    }

    final var createTokenRequest = new CreateTokenRequest(subject, tokenType, expired, data);
    final var token = tokenService.createToken(createTokenRequest);
    final Long ttl = tokenType.equals(ACCESS_TOKEN) ? propertiesConfiguration.getAccessTokenTtl() : propertiesConfiguration.getRefreshTokenTtl();

    redisTemplate.opsForValue().set(
          createTokenRedisKey(subject, tokenType, deviceType),
          token,
          ttl,
          TimeUnit.MILLISECONDS
    );

    return token;
  }

  private void equalPassword(String passwordRaw, String passwordEncrypted) {
    if (!getPasswordEncoder().matches(passwordRaw, passwordEncrypted)) {
      throw new PasswordIncorrectException();
    }
  }

  private String createTokenRedisKey(Long userId, TokenType tokenType, String deviceType) {
    return "VOCAB_LEARNING_" + userId + "_" + tokenType.name() + "_" + deviceType;
  }
} 