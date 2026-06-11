package com.tournament.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatchResultRequest {

    @NotNull(message = "Score for team 1 is required")
    @Min(value = 0, message = "Score cannot be negative")
    private Integer scoreTeam1;

    @NotNull(message = "Score for team 2 is required")
    @Min(value = 0, message = "Score cannot be negative")
    private Integer scoreTeam2;

    // Required when scores are equal — admin picks the winner
    private Long winnerTeamId;
}