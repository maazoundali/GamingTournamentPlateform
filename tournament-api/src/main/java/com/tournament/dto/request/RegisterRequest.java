package com.tournament.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50)
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6)
    private String password;

    @NotBlank(message = "Nickname is required")
    @Size(min = 2, max = 50)
    private String nickname;

    private String country;

    // ── New optional fields ────────────────────────────
    private String gender;    // "MALE", "FEMALE", "OTHER"

    @Min(value = 13, message = "Must be at least 13 years old")
    @Max(value = 100, message = "Invalid age")
    private Integer age;
}