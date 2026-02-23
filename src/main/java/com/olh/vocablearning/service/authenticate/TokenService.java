package com.olh.vocablearning.service.authenticate;

import com.olh.vocablearning.constants.TokenType;
import com.olh.vocablearning.dto.request.authenticate.CreateTokenRequest;
import io.jsonwebtoken.Claims;


public interface TokenService {
    String createToken(CreateTokenRequest request);
    String getTokenSubject(String token, TokenType tokenType);
    Boolean validateToken(String token, String usernameLogin, TokenType tokenType);
    Claims extractAllClaims(String token, TokenType tokenType);
    <T> T getTokenClaim(String token, String claimName, Class<T> claimType);
} 