package com.devandre.rentalx.auth.domain;

import com.devandre.rentalx.ApplicationProperties;
import com.devandre.rentalx.auth.domain.models.JwtToken;
import com.devandre.rentalx.users.domain.models.UserDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
class JwtTokenHelper {
  private final JwtEncoder encoder;
  private final JwtDecoder refreshTokenDecoder;
  private final ApplicationProperties properties;

  JwtTokenHelper(
      JwtEncoder encoder,
      @Qualifier("refreshTokenJwtDecoder") JwtDecoder refreshTokenDecoder,
      ApplicationProperties properties) {
    this.encoder = encoder;
    this.refreshTokenDecoder = refreshTokenDecoder;
    this.properties = properties;
  }

  JwtToken generateAccessToken(UserDto userDto) {
    Instant now = Instant.now();
    Instant expiresAt = now.plusSeconds(properties.jwt().expiresInSeconds());
    String jwtId = UUID.randomUUID().toString();
    JwtClaimsSet claims = JwtClaimsSet.builder()
        .id(jwtId)
        .issuer(properties.jwt().issuer())
        .issuedAt(now)
        .expiresAt(expiresAt)
        .subject(userDto.email())
        .claim("user_id", userDto.id())
        .claim("token_type", "access")
        .claim("roles", List.of(userDto.role().name()))
        .build();
    var token = this.encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    return new JwtToken(token, expiresAt, jwtId);
  }

  JwtToken generateRefreshToken(UserDto userDto) {
    Instant now = Instant.now();
    Instant expiresAt = now.plusSeconds(properties.jwt().refreshExpiresInSeconds());
    String jwtId = UUID.randomUUID().toString();
    JwtClaimsSet claims = JwtClaimsSet.builder()
        .id(jwtId)
        .issuer(properties.jwt().issuer())
        .issuedAt(now)
        .expiresAt(expiresAt)
        .subject(userDto.email())
        .claim("user_id", userDto.id())
        .claim("token_type", "refresh")
        .build();
    var token = this.encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    return new JwtToken(token, expiresAt, jwtId);
  }

  RefreshTokenPrincipal parseRefreshToken(String refreshToken) {
    try {
      Jwt jwt = refreshTokenDecoder.decode(refreshToken);
      Number userIdClaim = jwt.getClaim("user_id");
      Long userId = userIdClaim != null ? userIdClaim.longValue() : null;
      if (userId == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
        throw new BadCredentialsException("Refresh token payload is invalid");
      }
      return new RefreshTokenPrincipal(userId, jwt.getSubject(), jwt.getId());
    } catch (BadCredentialsException e) {
      throw e;
    } catch (Exception e) {
      throw new BadCredentialsException("Invalid refresh token", e);
    }
  }

  record RefreshTokenPrincipal(Long userId, String email, String jwtId) {}
}
