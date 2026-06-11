package com.tournament.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GameRequest {

    @NotBlank(message = "Game name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Size(max = 50, message = "Genre must not exceed 50 characters")
    private String genre;

    private String description;

    private String coverUrl;
}