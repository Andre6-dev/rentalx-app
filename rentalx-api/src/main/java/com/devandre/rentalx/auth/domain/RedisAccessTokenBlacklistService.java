package com.devandre.rentalx.auth.domain;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
class RedisAccessTokenBlacklistService implements AccessTokenBlacklistService {
  private static final String KEY_PREFIX = "auth:blacklist:access:";

  private final StringRedisTemplate redisTemplate;

  RedisAccessTokenBlacklistService(StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  @Override
  public void blacklist(String jwtId, Instant expiresAt) {
    if (jwtId == null || jwtId.isBlank() || expiresAt == null) {
      return;
    }

    Duration ttl = Duration.between(Instant.now(), expiresAt);
    if (ttl.isNegative() || ttl.isZero()) {
      return;
    }

    redisTemplate.opsForValue().set(key(jwtId), "1", ttl);
  }

  @Override
  public boolean isBlacklisted(String jwtId) {
    if (jwtId == null || jwtId.isBlank()) {
      return false;
    }
    Boolean hasKey = redisTemplate.hasKey(key(jwtId));
    return Boolean.TRUE.equals(hasKey);
  }

  private String key(String jwtId) {
    return KEY_PREFIX + jwtId;
  }
}
