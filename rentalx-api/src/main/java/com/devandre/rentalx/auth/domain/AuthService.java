package com.devandre.rentalx.auth.domain;

import com.devandre.rentalx.auth.domain.models.LoginCmd;
import com.devandre.rentalx.auth.domain.models.LoginResult;
import com.devandre.rentalx.notification.EmailService;
import com.devandre.rentalx.shared.BadRequestException;
import com.devandre.rentalx.users.UsersAPI;
import com.devandre.rentalx.users.domain.models.CreateUserCmd;
import com.devandre.rentalx.users.domain.models.UserDto;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class AuthService {
  private final AuthenticationManager authManager;
  private final JwtTokenHelper tokenProvider;
  private final UsersAPI usersAPI;
  private final EmailService emailService;
  private final EmailVerificationTokenRepository emailVerificationTokenRepository;
  private final PasswordResetTokenRepository passwordResetTokenRepository;
  private final RefreshTokenRepository refreshTokenRepository;
  private final TokenValueFactory tokenValueFactory;
  private final AccessTokenBlacklistService accessTokenBlacklistService;

  AuthService(
      AuthenticationManager authManager,
      JwtTokenHelper tokenProvider,
      UsersAPI usersAPI,
      EmailService emailService,
      EmailVerificationTokenRepository emailVerificationTokenRepository,
      PasswordResetTokenRepository passwordResetTokenRepository,
      RefreshTokenRepository refreshTokenRepository,
      TokenValueFactory tokenValueFactory,
      AccessTokenBlacklistService accessTokenBlacklistService) {
    this.authManager = authManager;
    this.tokenProvider = tokenProvider;
    this.usersAPI = usersAPI;
    this.emailService = emailService;
    this.emailVerificationTokenRepository = emailVerificationTokenRepository;
    this.passwordResetTokenRepository = passwordResetTokenRepository;
    this.refreshTokenRepository = refreshTokenRepository;
    this.tokenValueFactory = tokenValueFactory;
    this.accessTokenBlacklistService = accessTokenBlacklistService;
  }

  @Transactional
  public UserDsto register(CreateUserCmd cmd) {
    var user = usersAPI.createUser(cmd);
    createAndSendEmailVerificationToken(user);
    return user;
  }

  public LoginResult authenticate(LoginCmd request) {
    var auth = new UsernamePasswordAuthenticationToken(request.email(), request.password());
    var authentication = authManager.authenticate(auth);

    var user = loadUser(authentication.getName());
    ensureUserCanAuthenticate(user);

    var accessToken = tokenProvider.generateAccessToken(user);
    var refreshToken = tokenProvider.generateRefreshToken(user);
    persistRefreshToken(user.id(), refreshToken);
    return new LoginResult(
        accessToken.token(),
        accessToken.expiresAt(),
        refreshToken.token(),
        refreshToken.expiresAt(),
        user.id(),
        user.name(),
        user.email(),
        user.role().name());
  }

  public LoginResult refresh(String refreshToken) {
    var principal = tokenProvider.parseRefreshToken(refreshToken);
    var user = loadUser(principal.email());
    ensureUserCanAuthenticate(user);
    var storedToken = getActiveRefreshToken(refreshToken, user.id());
    if (!storedToken.getJwtId().equals(principal.jwtId())) {
      throw new BadCredentialsException("Refresh token is invalid");
    }
    storedToken.setUsedAt(Instant.now());

    if (!user.id().equals(principal.userId())) {
      throw new UsernameNotFoundException("User not found for refresh token");
    }

    var accessToken = tokenProvider.generateAccessToken(user);
    var renewedRefreshToken = tokenProvider.generateRefreshToken(user);
    persistRefreshToken(user.id(), renewedRefreshToken);
    return new LoginResult(
        accessToken.token(),
        accessToken.expiresAt(),
        renewedRefreshToken.token(),
        renewedRefreshToken.expiresAt(),
        user.id(),
        user.name(),
        user.email(),
        user.role().name());
  }

  @Transactional
  public void verifyEmail(String token) {
    var verificationToken =
        emailVerificationTokenRepository
            .findByToken(token)
            .orElseThrow(() -> new BadRequestException("Invalid email verification token"));
    validateActiveToken(
        verificationToken.getExpiresAt(),
        verificationToken.getVerifiedAt(),
        verificationToken.getRevokedAt(),
        "Email verification token is invalid or expired");

    usersAPI.markEmailAsVerified(verificationToken.getUserId());
    verificationToken.setVerifiedAt(Instant.now());
    revokeOutstandingVerificationTokens(verificationToken.getUserId(), verificationToken.getToken());
  }

  @Transactional
  public void requestPasswordReset(String email) {
    usersAPI.findByEmail(email).ifPresent(this::createAndSendPasswordResetToken);
  }

  @Transactional
  public void resetPassword(String token, String newPassword) {
    var passwordResetToken =
        passwordResetTokenRepository
            .findByToken(token)
            .orElseThrow(() -> new BadRequestException("Invalid password reset token"));
    validateActiveToken(
        passwordResetToken.getExpiresAt(),
        passwordResetToken.getUsedAt(),
        passwordResetToken.getRevokedAt(),
        "Password reset token is invalid or expired");

    usersAPI.updatePassword(passwordResetToken.getUserId(), newPassword);
    passwordResetToken.setUsedAt(Instant.now());
    revokeOutstandingPasswordResetTokens(passwordResetToken.getUserId(), passwordResetToken.getToken());
    revokeAllRefreshTokens(passwordResetToken.getUserId());
  }

  @Transactional
  public void logout(Authentication authentication, String accessJwtId, Instant accessExpiresAt, String refreshToken) {
    if (authentication == null || accessJwtId == null || accessExpiresAt == null) {
      throw new BadRequestException("Access token context is required");
    }

    accessTokenBlacklistService.blacklist(accessJwtId, accessExpiresAt);

    if (refreshToken == null || refreshToken.isBlank()) {
      return;
    }

    var currentUser = loadUser(authentication.getName());
    refreshTokenRepository
        .findByToken(refreshToken)
        .filter(t -> t.getUserId().equals(currentUser.id()))
        .ifPresent(
            t -> {
              if (t.getUsedAt() == null && t.getRevokedAt() == null) {
                t.setRevokedAt(Instant.now());
              }
            });
  }

  private UserDto loadUser(String email) {
    return usersAPI
        .findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
  }

  private void ensureUserCanAuthenticate(UserDto user) {
    if (!Boolean.TRUE.equals(user.enabled())) {
      throw new BadRequestException("User account is disabled");
    }
    if (!Boolean.TRUE.equals(user.emailVerified())) {
      throw new BadRequestException("Email is not verified");
    }
  }

  private void createAndSendEmailVerificationToken(UserDto user) {
    revokeOutstandingVerificationTokens(user.id(), null);

    var entity = new EmailVerificationTokenEntity();
    entity.setUserId(user.id());
    entity.setToken(tokenValueFactory.createOpaqueToken());
    entity.setExpiresAt(Instant.now().plusSeconds(24 * 60 * 60));
    emailVerificationTokenRepository.save(entity);

    emailService.send(
        user.email(),
        "Verify your email",
        """
            Your email verification token is: %s
            """
            .formatted(entity.getToken()));
  }

  private void createAndSendPasswordResetToken(UserDto user) {
    revokeOutstandingPasswordResetTokens(user.id(), null);

    var entity = new PasswordResetTokenEntity();
    entity.setUserId(user.id());
    entity.setToken(tokenValueFactory.createOpaqueToken());
    entity.setExpiresAt(Instant.now().plusSeconds(60 * 60));
    passwordResetTokenRepository.save(entity);

    emailService.send(
        user.email(),
        "Reset your password",
        """
            Your password reset token is: %s
            """
            .formatted(entity.getToken()));
  }

  private void persistRefreshToken(Long userId, com.devandre.rentalx.auth.domain.models.JwtToken refreshToken) {
    var entity = new RefreshTokenEntity();
    entity.setUserId(userId);
    entity.setToken(refreshToken.token());
    entity.setJwtId(refreshToken.jwtId());
    entity.setExpiresAt(refreshToken.expiresAt());
    refreshTokenRepository.save(entity);
  }

  private RefreshTokenEntity getActiveRefreshToken(String token, Long userId) {
    var refreshToken =
        refreshTokenRepository
            .findByToken(token)
            .orElseThrow(() -> new BadCredentialsException("Refresh token is invalid"));
    validateActiveToken(
        refreshToken.getExpiresAt(),
        refreshToken.getUsedAt(),
        refreshToken.getRevokedAt(),
        "Refresh token is invalid or expired");
    if (!refreshToken.getUserId().equals(userId)) {
      throw new BadCredentialsException("Refresh token does not belong to the user");
    }
    return refreshToken;
  }

  private void revokeOutstandingVerificationTokens(Long userId, String keepToken) {
    for (var token : emailVerificationTokenRepository.findAllByUserIdAndVerifiedAtIsNullAndRevokedAtIsNull(userId)) {
      if (keepToken == null || !keepToken.equals(token.getToken())) {
        token.setRevokedAt(Instant.now());
      }
    }
  }

  private void revokeOutstandingPasswordResetTokens(Long userId, String keepToken) {
    for (var token : passwordResetTokenRepository.findAllByUserIdAndUsedAtIsNullAndRevokedAtIsNull(userId)) {
      if (keepToken == null || !keepToken.equals(token.getToken())) {
        token.setRevokedAt(Instant.now());
      }
    }
  }

  private void revokeAllRefreshTokens(Long userId) {
    for (var token : refreshTokenRepository.findAllByUserIdAndUsedAtIsNullAndRevokedAtIsNull(userId)) {
      token.setRevokedAt(Instant.now());
    }
  }

  private void validateActiveToken(
      Instant expiresAt,
      Instant usedOrVerifiedAt,
      Instant revokedAt,
      String message) {
    if (expiresAt == null || expiresAt.isBefore(Instant.now()) || usedOrVerifiedAt != null || revokedAt != null) {
      throw new BadRequestException(message);
    }
  }
}
