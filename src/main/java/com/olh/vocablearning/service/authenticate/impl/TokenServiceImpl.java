package com.olh.vocablearning.service.authenticate.impl;

import com.olh.vocablearning.configuration.PropertiesConfiguration;
import com.olh.vocablearning.constants.TokenType;
import com.olh.vocablearning.dto.request.authenticate.CreateTokenRequest;
import com.olh.vocablearning.exception.base.InternalServerError;
import com.olh.vocablearning.exception.token.TokenInvalidException;
import com.olh.vocablearning.service.authenticate.TokenService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.Objects;
import java.util.function.Function;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

  private final PropertiesConfiguration propertiesConfiguration;

  @Override
  public String createToken(CreateTokenRequest request) {
    log.info("=== Start create token with request: {}", request);

    var now = new Date();
    var expired = new Date(now.getTime() + request.getExpiredSeconds());

    return Jwts.builder()
          .setClaims(request.getData())
          .setSubject(String.valueOf(request.getSubject()))
          .setIssuedAt(now)
          .setExpiration(expired)
          .signWith(getSecretKey(request.getTokenType()), SignatureAlgorithm.HS256).compact();
  }

  @Override
  public String getTokenSubject(String token, TokenType tokenType) {
    log.debug("=== Start get token: {} subject with type: {}", token, tokenType);
    try {
      return this.extractUserId(token, tokenType);
    } catch (ExpiredJwtException | MalformedJwtException e) {
      log.error("=== (getTokenSubject) message: {}", e.getMessage());
      throw new TokenInvalidException();
    } catch (Exception e) {
      log.error("=== (getTokenSubject) message: {}", e.getMessage());
      throw new InternalServerError();
    }
  }

  @Override
  public Boolean validateToken(String token, String userId, TokenType tokenType) {
    final String username = extractUserId(token, tokenType);
    return (Objects.equals(username, userId) && !isTokenExpired(token, tokenType));
  }

  @Override
  public <T> T getTokenClaim(String token, String claimName, Class<T> claimType) {
    log.debug("=== Start get token claim: {} with name: {} and type: {}", token, claimName, claimType);
    try {
      final Claims claims = extractAllClaims(token, TokenType.ACCESS_TOKEN);
      return claims.get(claimName, claimType);
    } catch (ExpiredJwtException | MalformedJwtException e) {
      log.error("=== (getTokenClaim) message: {}", e.getMessage());
      throw new TokenInvalidException();
    } catch (Exception e) {
      log.error("=== (getTokenClaim) message: {}", e.getMessage());
      throw new InternalServerError();
    }
  }

  private Key getSecretKey(TokenType tokenType) {
    switch (tokenType) {
      case ACCESS_TOKEN -> {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(propertiesConfiguration.getAccessTokenSecretKey()));
      }
      case REFRESH_TOKEN -> {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(propertiesConfiguration.getRefreshTokenSecretKey()));
      }
      default -> {
        log.info("TokenType: {} is not supported", tokenType);
        throw new InternalServerError();
      }
    }
  }

  private String extractUserId(String token, TokenType tokenType) {
    return extractClaim(token, Claims::getSubject, tokenType);
  }

  private Date extractExpiration(String token, TokenType tokenType) {
    return extractClaim(token, Claims::getExpiration, tokenType);
  }

  private <T> T extractClaim(String token, Function<Claims, T> claimsResolver, TokenType tokenType) {
    final Claims claims = extractAllClaims(token, tokenType);
    return claimsResolver.apply(claims);
  }

  @Override
  public Claims extractAllClaims(String token, TokenType tokenType) {
    return Jwts
          .parserBuilder()
          .setSigningKey(getSecretKey(tokenType))
          .build()
          .parseClaimsJws(token)
          .getBody();
  }

  private Boolean isTokenExpired(String token, TokenType tokenType) {
    return extractExpiration(token, tokenType).before(new Date());
  }

}