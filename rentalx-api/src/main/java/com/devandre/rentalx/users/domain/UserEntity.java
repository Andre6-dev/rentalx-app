package com.devandre.rentalx.users.domain;

import com.devandre.rentalx.shared.BaseEntity;
import com.devandre.rentalx.users.domain.models.AuthProvider;
import com.devandre.rentalx.users.domain.models.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
class UserEntity extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_id_generator")
  @SequenceGenerator(name = "user_id_generator", sequenceName = "user_id_seq")
  private Long id;

  @Column(nullable = false)
  private String firstName;

  @Column(nullable = false)
  private String lastName;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false)
  private String password;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private Role role;

  @Enumerated(EnumType.STRING)
  @Column(name = "auth_provider", nullable = false, length = 20)
  private AuthProvider authProvider;

  private String profilePictureUrl;

  private String address;

  private Boolean emailVerified = false;

  private Boolean enabled = true;
}
