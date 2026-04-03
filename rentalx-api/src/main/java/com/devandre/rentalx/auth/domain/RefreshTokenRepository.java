package com.devandre.rentalx.auth.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {
  Optional<RefreshTokenEntity> findByToken(String token);

  List<RefreshTokenEntity> findAllByUserIdAndUsedAtIsNullAndRevokedAtIsNull(Long userId);
}
