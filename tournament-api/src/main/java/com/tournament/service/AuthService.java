package com.tournament.service;

import com.tournament.dto.request.LoginRequest;
import com.tournament.dto.request.RefreshRequest;
import com.tournament.dto.request.RegisterRequest;
import com.tournament.dto.response.AuthResponse;
import com.tournament.entity.Player;
import com.tournament.entity.RefreshToken;
import com.tournament.exception.BusinessException;
import com.tournament.repository.PlayerRepository;
import com.tournament.repository.UserRepository;
import com.tournament.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository        userRepository;
    private final PlayerRepository      playerRepository;
    private final PasswordEncoder       passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil               jwtUtil;
    private final RefreshTokenService   refreshTokenService;

    // ── Register ───────────────────────────────────────

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registration attempt for username={}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername()))
            throw new BusinessException(
                "Username already taken: " + request.getUsername());

        if (userRepository.existsByEmail(request.getEmail()))
            throw new BusinessException(
                "Email already registered: " + request.getEmail());

        if (playerRepository.existsByNickname(request.getNickname()))
            throw new BusinessException(
                "Nickname already taken: " + request.getNickname());

        Player player = new Player();
        player.setUsername(request.getUsername());
        player.setEmail(request.getEmail());
        player.setPassword(passwordEncoder.encode(request.getPassword()));
        player.setNickname(request.getNickname());
        player.setCountry(request.getCountry());
        player.setGender(request.getGender());   // ← add
        player.setAge(request.getAge());    

        Player saved = playerRepository.save(player);

        // Generate both tokens
        String accessToken = jwtUtil.generateToken(
                buildUserDetails(saved.getUsername(), "ROLE_PLAYER"),
                saved.getId(),
                "PLAYER"
        );

        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(saved.getId());

        log.info("Player registered successfully: id={}, username={}", saved.getId(), saved.getUsername());
        return new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                saved.getId(),
                saved.getUsername(),
                saved.getEmail(),
                "PLAYER"
        );
    }

    // ── Login ──────────────────────────────────────────

    @Transactional
public AuthResponse login(LoginRequest request) {
    log.info("Login attempt for username={}", request.getUsername());

    // Catch authentication failures explicitly
    Authentication authentication;
    try {
        authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getUsername(),
                request.getPassword()
            )
        );
    } catch (BadCredentialsException ex) {
        log.warn("Login failed — bad credentials for username={}", request.getUsername());
        throw new BusinessException("Invalid username or password.");
    } catch (Exception ex) {
        log.error("Login failed — unexpected error for username={}", request.getUsername(), ex);
        throw new BusinessException("Authentication failed.");
    }

    var user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new BusinessException("User not found"));

    UserDetails userDetails = (UserDetails) authentication.getPrincipal();

    String accessToken = jwtUtil.generateToken(
            userDetails,
            user.getId(),
            user.getRole().name()
    );

    RefreshToken refreshToken =
            refreshTokenService.createRefreshToken(user.getId());

    log.info("Login successful for username={}, role={}", user.getUsername(), user.getRole());
    return new AuthResponse(
            accessToken,
            refreshToken.getToken(),
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole().name()
    );
}

    // ── Refresh Access Token ───────────────────────────

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        // Validate the refresh token
        RefreshToken refreshToken = refreshTokenService
                .validateRefreshToken(request.getRefreshToken());

        var user = refreshToken.getUser();

        // Issue new access token
        String newAccessToken = jwtUtil.generateToken(
                buildUserDetails(user.getUsername(),
                    "ROLE_" + user.getRole().name()),
                user.getId(),
                user.getRole().name()
        );

        return new AuthResponse(
                newAccessToken,
                refreshToken.getToken(),   // same refresh token
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    // ── Logout (revoke refresh token) ──────────────────

    @Transactional
    public void logout(Long userId) {
        log.info("Logout for userId={}", userId);
        refreshTokenService.revokeByUserId(userId);
    }

    // ── Helper ─────────────────────────────────────────

    private UserDetails buildUserDetails(String username, String role) {
        return org.springframework.security.core.userdetails.User
                .withUsername(username)
                .password("")
                .authorities(role)
                .build();
    }
}