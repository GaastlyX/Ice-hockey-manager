package cz.muni.fi.pa165.icehockeymanager.user.config;

import io.swagger.v3.oas.models.security.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "Bearer";

    @Bean
    public OpenApiCustomizer openApiCustomizer(@Value("${spring.security.oauth2.authorizationserver.issuer}") String issuer) {
        return openApi -> {
            openApi.addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
            openApi.getComponents()
                    .addSecuritySchemes(BEARER_SCHEME,
                            new SecurityScheme()
                                    .type(SecurityScheme.Type.OAUTH2)
                                    .flows(new OAuthFlows()
                                            .authorizationCode(new OAuthFlow()
                                                    .authorizationUrl(issuer + "/oauth2/authorize")
                                                    .tokenUrl(issuer + "/oauth2/token")
                                                    .scopes(new Scopes()
                                                            .addString("openid", "OpenID Connect")
                                                            .addString("profile", "User profile")
                                                            .addString("test_read", "Read access")
                                                            .addString("test_write", "Write access")
                                                    )
                                            )
                                    )
                    );
        };
    }
}
