package com.devandre.rentalx.auth.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface PasswordResetTokenRepository extends JpaRepository<PasswordResetTokenEntity, Long> {
  Optional<PasswordResetTokenEntity> findByToken(String token);

  List<PasswordResetTokenEntity> findAllByUserIdAndUsedAtIsNullAndRevokedAtIsNull(Long userId);
}
