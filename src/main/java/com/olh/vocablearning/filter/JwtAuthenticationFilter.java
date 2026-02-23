package com.olh.vocablearning.filter;


import com.olh.vocablearning.constants.TokenType;
import com.olh.vocablearning.exception.base.BaseException;
import com.olh.vocablearning.service.UserService;
import com.olh.vocablearning.service.authenticate.TokenService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;


import static com.olh.vocablearning.constants.VocabularyConstants.AuditorConstant.BEARER_TOKEN_TYPE_START;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final TokenService tokenService;
  private final RedisTemplate<String, String> redisTemplate;
  private final UserService userService;

  @Override
  protected void doFilterInternal(
        HttpServletRequest request,
        @NotNull HttpServletResponse response,
        @NotNull FilterChain filterChain
  ) throws ServletException, IOException {
    log.debug("=== Start filter jwt");
    log.debug("Request: {}", request.toString());

    final var accessTokenBearer = request.getHeader(AUTHORIZATION);

    log.info("token:{}",accessTokenBearer);
    if (Objects.isNull(accessTokenBearer) || !accessTokenBearer.startsWith(BEARER_TOKEN_TYPE_START)) {
      log.debug("Token null or invalid, token: {}", accessTokenBearer);
      filterChain.doFilter(request, response);
      return;
    }
    final var accessToken = accessTokenBearer.substring(BEARER_TOKEN_TYPE_START.length());
    log.debug("Access_token: {}", accessToken);

    try {
      final var userId = Long.parseLong(tokenService.getTokenSubject(accessToken, TokenType.ACCESS_TOKEN));
      
      // Lấy deviceType từ token
      final var deviceType = tokenService.getTokenClaim(accessToken, "device_type", String.class);
      log.debug("UserId: {}", userId);
      log.debug("DeviceType: {}", deviceType);

      var accessTokenRedisKey = "VOCAB_LEARNING_" + userId + "_" + TokenType.ACCESS_TOKEN.name() + "_" + deviceType;

      var accessTokenOnRedis = redisTemplate.opsForValue().get(accessTokenRedisKey);

      if (!Objects.equals(accessTokenOnRedis, accessToken)) {
        log.debug("Token not found on system(redis)");
        filterChain.doFilter(request, response);
        return;
      }

      final var user = userService.getEntity(userId);
      log.debug("User: {}", user);
      if (Objects.isNull(user)) {
        log.debug("User not found with id: {}", userId);
        filterChain.doFilter(request, response);
        return;
      }

      var authentication = new UsernamePasswordAuthenticationToken(
            user.getId(),
            null,
            new ArrayList<>()

      );
      SecurityContextHolder.getContext().setAuthentication(authentication);
      filterChain.doFilter(request, response);

    } catch (ExpiredJwtException e) {
      handleException(e, response, HttpServletResponse.SC_UNAUTHORIZED, "Token expired");
    } catch (SignatureException | MalformedJwtException e) {
      handleException(e, response, HttpServletResponse.SC_UNAUTHORIZED, "Token invalid");
    } catch (BaseException e) {
      handleException(e, response, e.getStatus(), e.getMessage());
    } catch (Exception e) {
      handleException(e, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Internal server error");
    }
  }

  private void handleException(Exception e, HttpServletResponse response, int status, String message) throws IOException {
    log.error("(doFilterInternal): {}", e.getMessage());
    response.sendError(status, message);
  }
}
