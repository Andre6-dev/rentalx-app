package com.devandre.rentalx.auth.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationTokenEntity, Long> {
  Optional<EmailVerificationTokenEntity> findByToken(String token);

  List<EmailVerificationTokenEntity> findAllByUserIdAndVerifiedAtIsNullAndRevokedAtIsNull(Long userId);
}
