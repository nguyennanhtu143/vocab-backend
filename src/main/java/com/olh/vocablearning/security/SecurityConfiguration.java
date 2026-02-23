package com.olh.vocablearning.security;

import com.olh.vocablearning.filter.JwtAuthenticationFilter;
import com.olh.vocablearning.security.error.handler.CustomAuthenticationErrorHandler;
import com.olh.vocablearning.security.error.handler.CustomerAuthorizationErrorHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static com.olh.vocablearning.constants.VocabularyConstants.AuditorConstant.MATCHER_USER_API;


@Configuration
public class SecurityConfiguration {
  private final CustomAuthenticationErrorHandler customAuthenticationErrorHandler;
  private final CustomerAuthorizationErrorHandler customerAuthorizationErrorHandler;
  private final JwtAuthenticationFilter jwtAuthenticationFilter;

  public SecurityConfiguration(
        @Qualifier("delegatedAuthenticationEntryPoint") CustomAuthenticationErrorHandler customAuthenticationErrorHandler,
        CustomerAuthorizationErrorHandler customerAuthorizationErrorHandler, JwtAuthenticationFilter jwtAuthenticationFilter
  ) {
    this.customAuthenticationErrorHandler = customAuthenticationErrorHandler;
    this.customerAuthorizationErrorHandler = customerAuthorizationErrorHandler;
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
  }

  @Bean
  @Profile("!local")
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
          .cors(httpSecurityCorsConfigurer -> corsConfigurationSource())
          .authorizeHttpRequests(
                authorizeRequests -> {
                  authorizeRequests.requestMatchers(MATCHER_USER_API).permitAll();
                  authorizeRequests.anyRequest().authenticated();
                }
          )
          .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
          .exceptionHandling(httpSecurityExceptionHandlingConfigurer -> {
            httpSecurityExceptionHandlingConfigurer.authenticationEntryPoint(customAuthenticationErrorHandler);
            httpSecurityExceptionHandlingConfigurer.accessDeniedHandler(customerAuthorizationErrorHandler);
          });

    return http.build();
  }

  @Bean
  @Profile("local")
  public SecurityFilterChain securityFilterChainLocal(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
          .cors(httpSecurityCorsConfigurer -> corsConfigurationSource())
          .authorizeHttpRequests(
                authorizeRequests -> {
                  authorizeRequests.requestMatchers(MATCHER_USER_API).permitAll();
                  authorizeRequests.anyRequest().authenticated();
                }
          )
          .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
          .exceptionHandling(httpSecurityExceptionHandlingConfigurer -> {
            httpSecurityExceptionHandlingConfigurer.authenticationEntryPoint(customAuthenticationErrorHandler);
            httpSecurityExceptionHandlingConfigurer.accessDeniedHandler(customerAuthorizationErrorHandler);
          });

    return http.build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.addAllowedHeader("*");
    configuration.addAllowedOrigin("*");
    configuration.addAllowedMethod("*");
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}
