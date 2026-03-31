package com.devandre.rentalx.config;

import com.devandre.rentalx.ApplicationProperties;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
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
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

@Configuration
class JwtSecurityConfig {
  // Centralized app/security properties source (RSA keys, JWT settings, etc.).
  private final ApplicationProperties properties;

  JwtSecurityConfig(ApplicationProperties properties) {
    this.properties = properties;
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
    // Verifies incoming JWT signatures with the configured RSA public key.
    return NimbusJwtDecoder.withPublicKey(properties.jwt().publicKey()).build();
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
}
