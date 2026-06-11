package com.tournament.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponse {

    private String token;           // access token
    private String refreshToken;    // ← new
    private String type = "Bearer";
    private Long   userId;
    private String username;
    private String email;
    private String role;

    // ── Full constructor ───────────────────────────────
    public AuthResponse(String token, String refreshToken,
                        Long userId, String username,
                        String email, String role) {
        this.token        = token;
        this.refreshToken = refreshToken;
        this.userId       = userId;
        this.username     = username;
        this.email        = email;
        this.role         = role;
    }

    // ── Legacy constructor (for token-only responses) ──
    public AuthResponse(String token, Long userId,
                        String username, String email,
                        String role) {
        this.token    = token;
        this.userId   = userId;
        this.username = username;
        this.email    = email;
        this.role     = role;
    }
}