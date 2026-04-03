package com.devandre.rentalx.users;

import com.devandre.rentalx.users.domain.UserService;
import com.devandre.rentalx.users.domain.models.CreateUserCmd;
import com.devandre.rentalx.users.domain.models.UserDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UsersAPI {
  private final UserService userService;

  UsersAPI(UserService userService) {
    this.userService = userService;
  }

  public Optional<UserDto> findById(Long id) {
    return userService.findById(id);
  }

  public Optional<UserDto> findByEmailWithPassword(String email) {
    return userService.findByEmailWithPassword(email);
  }

  public Optional<UserDto> findByEmail(String email) {
    return userService.findByEmail(email);
  }

  public List<UserDto> findAllUsers() {
    return userService.findAllUsers();
  }

  public UserDto createUser(CreateUserCmd cmd) {
    return userService.createUser(cmd);
  }

  public void markEmailAsVerified(Long userId) {
    userService.markEmailAsVerified(userId);
  }

  public void updatePassword(Long userId, String rawPassword) {
    userService.updatePassword(userId, rawPassword);
  }
}
