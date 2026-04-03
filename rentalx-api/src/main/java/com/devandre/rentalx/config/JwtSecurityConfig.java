package com.devandre.rentalx.config;

import com.devandre.rentalx.ApplicationProperties;
import com.devandre.rentalx.auth.domain.AccessTokenBlacklistService;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

@Configuration
class JwtSecurityConfig {
  // Centralized app/security properties source (RSA keys, JWT settings, etc.).
  private final ApplicationProperties properties;
  private final AccessTokenBlacklistService accessTokenBlacklistService;

  JwtSecurityConfig(
      ApplicationProperties properties,
      AccessTokenBlacklistService accessTokenBlacklistService) {
    this.properties = properties;
    this.accessTokenBlacklistService = accessTokenBlacklistService;
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    // BCrypt hashes user passwords for DAO-based authentication.
    return new BCryptPasswordEncoder();
  }

  @Bean
  AuthenticationManager authenticationManager(UserDetailsService uds, PasswordEncoder pe) {
    // Delegates username/password login to UserDetailsService + PasswordEncoder.
    var authProvider = new DaoAuthenticationProvider(uds);
    authProvider.setPasswordEncoder(pe);

    return new ProviderManager(authProvider);
  }

  @Bean
  RoleHierarchy roleHierarchy() {
    // Grants ROLE_ADMIN all permissions from ROLE_USER.
    return RoleHierarchyImpl.fromHierarchy("ROLE_ADMIN > ROLE_USER");
  }

  @Bean
  JwtDecoder jwtDecoder() {
    var decoder = NimbusJwtDecoder.withPublicKey(properties.jwt().publicKey()).build();
    decoder.setJwtValidator(tokenValidator("access"));
    return decoder;
  }

  @Bean
  @Qualifier("refreshTokenJwtDecoder")
  JwtDecoder refreshTokenJwtDecoder() {
    var decoder = NimbusJwtDecoder.withPublicKey(properties.jwt().publicKey()).build();
    decoder.setJwtValidator(tokenValidator("refresh"));
    return decoder;
  }

  @Bean
  JwtEncoder jwtEncoder() {
    // Signs outgoing JWTs with the RSA private key and publishes matching JWK metadata.
    JWK jwk =
        new RSAKey.Builder(properties.jwt().publicKey())
            .privateKey(properties.jwt().privateKey())
            .build();
    JWKSource<SecurityContext> jwks = new ImmutableJWKSet<>(new JWKSet(jwk));
    return new NimbusJwtEncoder(jwks);
  }

  @Bean
  public JwtAuthenticationConverter jwtAuthenticationConverter() {
    // Maps token claim `roles` directly to Spring authorities (without ROLE_ prefix injection).
    var grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
    grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
    grantedAuthoritiesConverter.setAuthorityPrefix("");

    // Builds the authentication object used by resource server filters.
    var jwtAuthenticationConverter = new JwtAuthenticationConverter();
    jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
    return jwtAuthenticationConverter;
  }

  private OAuth2TokenValidator<Jwt> tokenValidator(String tokenType) {
    return new DelegatingOAuth2TokenValidator<>(
        JwtValidators.createDefaultWithIssuer(properties.jwt().issuer()),
        jwt -> {
          var actualTokenType = jwt.getClaimAsString("token_type");
          if (tokenType.equals(actualTokenType)) {
            if ("access".equals(tokenType) && accessTokenBlacklistService.isBlacklisted(jwt.getId())) {
              return OAuth2TokenValidatorResult.failure(
                  new OAuth2Error("invalid_token", "Token has been blacklisted", null));
            }
            return OAuth2TokenValidatorResult.success();
          }
          return OAuth2TokenValidatorResult.failure(
              new OAuth2Error("invalid_token", "Invalid token type", null));
        });
  }
}
