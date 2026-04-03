package com.devandre.rentalx.users.domain;

import com.devandre.rentalx.shared.BadRequestException;
import com.devandre.rentalx.users.domain.models.AuthProvider;
import com.devandre.rentalx.users.domain.models.CreateUserCmd;
import com.devandre.rentalx.users.domain.models.UserDto;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final UserMapper userMapper;

  UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.userMapper = userMapper;
  }

  @Transactional(readOnly = true)
  public Optional<UserDto> findById(Long id) {
    return userRepository.findById(id).map(userMapper::toUserDto);
  }

  @Transactional(readOnly = true)
  public List<UserDto> findAllUsers() {
    return userRepository.findAll().stream().map(userMapper::toUserDto).toList();
  }

  @Transactional(readOnly = true)
  public Optional<UserDto> findByEmail(String email) {
    return userRepository.findByEmailIgnoreCase(email).map(userMapper::toUserDto);
  }

  @Transactional(readOnly = true)
  public Optional<UserDto> findByEmailWithPassword(String email) {
    return userRepository.findByEmailIgnoreCase(email).map(userMapper::toUserDtoWithPassword);
  }

  @Transactional
  public UserDto createUser(CreateUserCmd cmd) {
    if (userRepository.findByEmailIgnoreCase(cmd.email()).isPresent()) {
      throw new BadRequestException("Email already registered");
    }

    var user = new UserEntity();
    user.setFirstName(cmd.firstName());
    user.setLastName(cmd.lastName());
    user.setEmail(cmd.email());
    user.setPassword(passwordEncoder.encode(cmd.password()));
    user.setRole(cmd.role());
    user.setAuthProvider(AuthProvider.LOCAL);
    return userMapper.toUserDto(userRepository.save(user));
  }

  @Transactional
  public void markEmailAsVerified(Long userId) {
    var user =
        userRepository.findById(userId).orElseThrow(() -> new BadRequestException("User not found"));
    user.setEmailVerified(true);
  }

  @Transactional
  public void updatePassword(Long userId, String rawPassword) {
    var user =
        userRepository.findById(userId).orElseThrow(() -> new BadRequestException("User not found"));
    user.setPassword(passwordEncoder.encode(rawPassword));
  }
}
