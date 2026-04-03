package com.devandre.rentalx.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
class WebSecurityConfig {
  private static final String[] PUBLIC_RESOURCES = {
    "/",
    "/favicon.ico",
    "/actuator/**",
    "/error",
    "/swagger-ui/**",
    "/v3/api-docs/**",
    "/scalar/**"
  };

  @Bean
  SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      JwtDecoder jwtDecoder,
      JwtAuthenticationConverter jwtAuthenticationConverter)
      throws Exception {
    http.securityMatcher("/api/**");
    http.csrf(CsrfConfigurer::disable);
    http.cors(CorsConfigurer::disable);

    http.authorizeHttpRequests(
        c ->
            c.requestMatchers(PUBLIC_RESOURCES)
                .permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**")
                .permitAll()
                .requestMatchers(
                    "/api/login",
                    "/api/auth/login",
                    "/api/auth/refresh",
                    "/api/auth/verify-email",
                    "/api/auth/password-reset/request",
                    "/api/auth/password-reset/reset")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/users")
                .permitAll()
                .requestMatchers(HttpMethod.GET, "/api/posts", "/api/posts/**")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/posts/*/comments")
                .permitAll()
                .anyRequest()
                .authenticated());

    http.oauth2ResourceServer(
        c ->
            c.jwt(
                jwt ->
                    jwt.decoder(jwtDecoder)
                        .jwtAuthenticationConverter(jwtAuthenticationConverter)));
    http.exceptionHandling(
        c -> c.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
    http.sessionManagement(
        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

    return http.build();
  }
}
