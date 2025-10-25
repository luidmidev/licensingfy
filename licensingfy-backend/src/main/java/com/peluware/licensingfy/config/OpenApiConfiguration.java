package com.peluware.licensingfy.config;

import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.Components;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.info.Contact;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.info.License;
import org.eclipse.microprofile.openapi.annotations.security.*;
import org.eclipse.microprofile.openapi.annotations.servers.Server;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@OpenAPIDefinition(
        tags = {
                @Tag(name = "Applications", description = "Operations related to applications"),
                @Tag(name = "Licences", description = "Operations related to licences"),
                @Tag(name = "Licence Verification", description = "Operations related to licence verification")
        },
        servers = {
                @Server(
                        url = "http://localhost:8080",
                        description = "Local development server"
                ),
        },
        info = @Info(
                title = "Licensingfy API",
                version = "1.0.1",
                contact = @Contact(
                        name = "Tech Support",
                        url = "https://peluware.com/support",
                        email = "contacto@peluware.com"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0.html"
                )
        ),
        security = {
                @SecurityRequirement(name = "keycloakAuth")
        },
        components = @Components(
                securitySchemes = {
                        @SecurityScheme(
                                securitySchemeName = "keycloakAuth",
                                type = SecuritySchemeType.OAUTH2,
                                flows = @OAuthFlows(
                                        authorizationCode = @OAuthFlow(
                                                authorizationUrl = "https://auth.sona.ec/realms/licencingfy-dev/protocol/openid-connect/auth",
                                                tokenUrl = "https://auth.sona.ec/realms/licencingfy-dev/protocol/openid-connect/token",
                                                refreshUrl = "https://auth.sona.ec/realms/licencingfy-dev/protocol/openid-connect/token",
                                                scopes = {
                                                        @OAuthScope(
                                                                name = "openid",
                                                                description = "OpenID Connect scope"
                                                        ),
                                                        @OAuthScope(
                                                                name = "profile",
                                                                description = "Access to profile information"
                                                        )
                                                }
                                        )
                                )
                        )
                }
        )
)
public class OpenApiConfiguration extends Application {
}
