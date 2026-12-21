package cl.duoc.purchase_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Monitoreo público
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/info"
                ).permitAll()

                // Realizar compras: ADMIN y USER
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/purchases",
                    "/api/purchases/**"
                ).hasAnyRole("ADMIN", "USER")

                // Consultar todas las compras: solo ADMIN
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/purchases"
                ).hasRole("ADMIN")

                // Consultar compras por evento: solo ADMIN
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/purchases/event/**"
                ).hasRole("ADMIN")

                // Consultar compras por usuario: ADMIN y USER
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/purchases/user/**"
                ).hasAnyRole("ADMIN", "USER")

                .anyRequest().authenticated()
            )

            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                    )
                )
            );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
            new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            List<String> roles =
                jwt.getClaimAsStringList("roles");

            if (roles == null) {
                return List.<GrantedAuthority>of();
            }

            Collection<GrantedAuthority> authorities =
                roles.stream()
                    .map(role -> (GrantedAuthority)
                        new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();

            return authorities;
        });

        return converter;
    }
}
