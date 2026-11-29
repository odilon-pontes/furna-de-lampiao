package com.furnadelampiao.config;

import com.furnadelampiao.security.RestAccessDeniedHandler;
import com.furnadelampiao.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] ENDPOINTS_PUBLICOS = {
            "/api/auth/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(ENDPOINTS_PUBLICOS).permitAll()
                        // Usuários: somente ADMINISTRADOR (precisa vir antes das regras genéricas)
                        .requestMatchers("/api/usuarios/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/api/**")
                                .hasAnyRole("CONSULTA", "PESQUISADOR", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/api/**")
                                .hasAnyRole("PESQUISADOR", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PUT, "/api/**")
                                .hasAnyRole("PESQUISADOR", "ADMINISTRADOR")
                        // PATCH não consta na spec; tratado como escrita para não ficar aberto a CONSULTA
                        .requestMatchers(HttpMethod.PATCH, "/api/**")
                                .hasAnyRole("PESQUISADOR", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/**")
                                .hasAnyRole("PESQUISADOR", "ADMINISTRADOR")
                        .anyRequest().authenticated())
                // 401/403 que chegam pelo ExceptionTranslationFilter (sem token, @PreAuthorize)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                // 401/403 gerados pelo filtro do resource server (token inválido/expirado)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));

        return http.build();
    }
}
