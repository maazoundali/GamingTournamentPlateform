package com.tournament.dto.request;

import com.tournament.enums.TournamentFormat;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TournamentRequest {

    @NotBlank(message = "Tournament name is required")
    @Size(max = 100)
    private String name;

    private String organizer;  

    private String description;

    @NotNull(message = "Game ID is required")
    private Long gameId;

    @NotNull(message = "Tournament format is required")
    private TournamentFormat format;

    @NotNull(message = "Team size is required")
    @Min(value = 1, message = "Team size must be at least 1")
    @Max(value = 5, message = "Team size cannot exceed 5")
    private Integer teamSize;

    @NotNull(message = "Max teams is required")
    @Min(value = 2, message = "Tournament must allow at least 2 teams")
    @Max(value = 64, message = "Tournament cannot exceed 64 teams")
    private Integer maxTeams;

    @NotNull(message = "Start date is required")
    @Future(message = "Start date must be in the future")
    private LocalDate startDate;

    private LocalDate endDate;
}