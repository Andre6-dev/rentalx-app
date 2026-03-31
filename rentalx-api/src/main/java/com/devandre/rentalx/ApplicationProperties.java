package com.devandre.rentalx;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@ConfigurationProperties(prefix = "blog")
@Validated
public record ApplicationProperties(
        String supportEmail,
        String emailServiceType,
        String newsletterJobCron,
        @DefaultValue("10") int postsPerPage,
        @Valid JwtProperties jwt,
        @Valid CorsProperties cors,
        @Valid OpenAPIProperties openApi) {

    public record JwtProperties(
            @NotEmpty String issuer,
            @NotNull Long expiresInSeconds,
            @NotNull RSAPublicKey publicKey,
            @NotNull RSAPrivateKey privateKey) {}

    public record CorsProperties(
            @DefaultValue("/api/**") String pathPattern,
            @DefaultValue("*") String allowedOrigins,
            @DefaultValue("*") String allowedMethods,
            @DefaultValue("*") String allowedHeaders) {}

    public record OpenAPIProperties(
            @DefaultValue("Rentalx API") String title,

            @DefaultValue("Rentalx API Swagger Documentation")
            String description,

            @DefaultValue("v1.0.0") String version,
            @Valid OpenAPIProperties.Contact contact) {

        public record Contact(
                @DefaultValue("Andre Gallegos") String name,
                @DefaultValue("support@devandre.in") String email) {}
    }
}
