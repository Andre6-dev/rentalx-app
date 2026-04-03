package com.devandre.rentalx.auth.domain;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
class TokenValueFactory {
  String createOpaqueToken() {
    return UUID.randomUUID().toString();
  }
}
