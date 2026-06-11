package com.tournament.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {

    @NotBlank(message = "Nickname is required")
    @Size(min = 2, max = 50)
    private String nickname;

    private String country;
    private String avatarUrl;

    // ── New optional fields ────────────────────────────
    private String gender;

    @Min(value = 13, message = "Must be at least 13 years old")
    @Max(value = 100, message = "Invalid age")
    private Integer age;
}