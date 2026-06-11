package com.tournament.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tournament.security.JwtAuthFilter;
import com.tournament.security.UserDetailsServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsServiceImpl userDetailsService;

    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private String allowedOrigins;

    // ── Password Encoder ───────────────────────────────────

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // ── Authentication Provider ────────────────────────────

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── Authentication Manager ─────────────────────────────

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ── Security Filter Chain ──────────────────────────────

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // ── Custom 401 response (JSON instead of redirect) ─
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    Map<String, Object> body = new HashMap<>();
                    body.put("status", 401);
                    body.put("error", "Unauthorized");
                    body.put("message", "Missing or invalid token");
                    new ObjectMapper().writeValue(response.getOutputStream(), body);
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    Map<String, Object> body = new HashMap<>();
                    body.put("status", 403);
                    body.put("error", "Forbidden");
                    body.put("message", "You don't have permission to access this resource");
                    new ObjectMapper().writeValue(response.getOutputStream(), body);
                })
            )

            .authorizeHttpRequests(auth -> auth

                // ── Swagger UI (dev only) ──────────────────────
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs",
                    "/v3/api-docs/**"
                ).permitAll()

                // ── Public endpoints ───────────────────────────
                .requestMatchers("/api/auth/**").permitAll()

                .requestMatchers(HttpMethod.GET, "/api/players/leaderboard").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/players/{id}").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/matches/**").authenticated()

                // GET games — public (both with and without trailing segments)
                .requestMatchers(HttpMethod.GET, "/api/games").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/games/**").permitAll()

                // GET tournaments — public
                .requestMatchers(HttpMethod.GET, "/api/tournaments").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/tournaments/**").permitAll()

                .requestMatchers(HttpMethod.POST, "/api/tournaments/*/register")
                .hasRole("PLAYER")
                // ── Admin-only endpoints ───────────────────────
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,   "/api/games/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/games/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/games/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,   "/api/tournaments/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/tournaments/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/tournaments/**").hasRole("ADMIN")

                .requestMatchers("/api/account/**").authenticated()
                .requestMatchers("/api/account/players/*/reset-password")
                .hasRole("ADMIN")
                // ── Player-only endpoints ──────────────────────
                .requestMatchers("/api/players/me/**").hasRole("PLAYER")
                // ── Team-only endpoints ──────────────────────
                .requestMatchers(HttpMethod.GET, "/api/teams/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/teams/**").hasRole("PLAYER")
                .requestMatchers(HttpMethod.DELETE, "/api/teams/**").authenticated()

                // ── Everything else requires authentication ─────
                .anyRequest().authenticated()
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── CORS Configuration ─────────────────────────────────

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();

    // ── Allowed origins (comma-separated via env var) ──
    List<String> origins = Arrays.stream(allowedOrigins.split(","))
            .map(String::trim)
            .toList();
    config.setAllowedOriginPatterns(origins);

    // ── Allowed methods ────────────────────────────────
    config.setAllowedMethods(List.of(
        "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
    ));

    // ── Allowed headers ────────────────────────────────
    config.setAllowedHeaders(List.of("*"));

    // ── Exposed headers ────────────────────────────────
    config.setExposedHeaders(List.of("Authorization", "X-Correlation-ID"));

    config.setAllowCredentials(true);
    config.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
}