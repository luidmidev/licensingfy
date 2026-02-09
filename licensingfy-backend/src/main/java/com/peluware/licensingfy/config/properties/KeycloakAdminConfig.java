package com.peluware.licensingfy.config.properties;

import io.smallrye.config.ConfigMapping;

import java.util.Optional;

@ConfigMapping(prefix = "keycloak.admin")
public interface KeycloakAdminConfig {

    String url();
    String realm();
    String clientId();

    // O usas credenciales de usuario...
    Optional<String> username();
    Optional<String> password();

    // ...o secreto
    Optional<String> clientSecret();
}
