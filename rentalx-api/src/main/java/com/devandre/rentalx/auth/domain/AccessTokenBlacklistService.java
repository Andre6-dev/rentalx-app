package com.devandre.rentalx.auth.domain;

import java.time.Instant;

public interface AccessTokenBlacklistService {
  void blacklist(String jwtId, Instant expiresAt);

  boolean isBlacklisted(String jwtId);
}
