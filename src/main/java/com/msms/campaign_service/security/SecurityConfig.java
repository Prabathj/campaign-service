package com.msms.campaign_service.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ){
        http
                .csrf(csrf-> csrf.disable())
                .sessionManagement(session-> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        ))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                HttpMethod.GET,
                                "/actuator/health",
                                "/actuator/health/**")
                            .permitAll()
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/campaigns")
                            .hasAuthority("create:campaigns")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/campaigns/*/upload-confirmation"
                                )
                             .hasAuthority("create:campaigns")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/campaigns/**")
                            .hasAuthority("read:campaigns")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/campaigns/*/process")
                            .hasAuthority("process:campaigns")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/campaigns/*/start")
                                .hasAuthority("start:campaigns")
                        .anyRequest()
                        .denyAll()
                        )
                .oauth2ResourceServer( resourceServer ->resourceServer
                        .jwt(jwt-> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                ))

                );

        return http.build();
    }

    /**
     * Maps Auth0's "permissions" claim to Spring Security authorities.
     *
     * By default, Spring reads "scope"/"scp" and prefixes each authority
     * with "SCOPE_". We instead read the RBAC permissions array and use
     * no prefix, allowing checks such as hasAuthority("create:campaigns").
     *
     * Requires Auth0's "Add Permissions in the Access Token" setting.
     * Checks assigned user permissions, rather than requested token scopes.
     */

    private JwtAuthenticationConverter jwtAuthenticationConverter(){
        JwtGrantedAuthoritiesConverter authoritiesConverter=
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("permissions");
        authoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter authenticationConverter=
                new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );
        return authenticationConverter;

    }
}
