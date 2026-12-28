package cz.muni.fi.pa165.icehockeymanager.core.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/swagger-ui/**", "/swagger-ui.html", "/api-docs/**", "/v3/api-docs/**",
                    "/actuator/**", "/api/test/seed/**"
                ).permitAll()
                // Admin-only: player management
                .requestMatchers(HttpMethod.POST, "/api/players").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/players/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/players/**").hasRole("ADMIN")
                // Admin-only: league management
                .requestMatchers(HttpMethod.POST, "/api/leagues").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/leagues/start").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/leagues/finish").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/leagues/*/teams/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/leagues/**").hasRole("ADMIN")
                // Admin-only: team creation/update
                .requestMatchers(HttpMethod.POST, "/api/teams").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/teams/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/teams/players/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/teams/players/**").hasRole("ADMIN")
                // Admin-only: match results
                .requestMatchers(HttpMethod.POST, "/api/matches/**").hasRole("ADMIN")
                // Manager only: self-registration as team manager
                .requestMatchers(HttpMethod.PATCH, "/api/teams/manager").hasRole("MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/transfers/**").hasRole("MANAGER")
                .requestMatchers(HttpMethod.PATCH, "/api/teams/**").hasAnyRole("ADMIN", "MANAGER")
                // Admin-only: look up any manager's team by ID
                .requestMatchers(HttpMethod.GET, "/api/teams/manager/**").hasRole("ADMIN")
                // All reads available to any authenticated user
                .requestMatchers(HttpMethod.GET, "/api/**").authenticated()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {
                jwt.decoder(jwtDecoder);
                jwt.jwtAuthenticationConverter(jwtAuthenticationConverter());
            }));
        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String role = jwt.getClaimAsString("role");
            if (role == null) return List.of();
            return List.<GrantedAuthority>of(new SimpleGrantedAuthority("ROLE_" + role));
        });
        return converter;
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${app.jwt.jwk-set-uri}") String jwkSetUri) {
        return NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
    }

}
