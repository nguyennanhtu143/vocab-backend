package com.olh.vocablearning.configuration.auditor;


import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Objects;
import java.util.Optional;

import static com.olh.vocablearning.constants.VocabularyConstants.AuditorConstant.ANONYMOUS;


@Slf4j
public class AuditorAwareImpl implements AuditorAware<Long> {

  @Override
  public Optional<Long> getCurrentAuditor() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    log.info("Authentication: " + authentication);

    if (Objects.nonNull(authentication) && !this.isAnonymous() && Objects.nonNull(authentication.getPrincipal())) {
      Long userId = (Long) authentication.getPrincipal();
      return Optional.of(userId);
    }
    return Optional.of(1L);
  }

  private boolean isAnonymous() {
    return SecurityContextHolder.getContext().getAuthentication().getName().equals(ANONYMOUS);
  }
}
