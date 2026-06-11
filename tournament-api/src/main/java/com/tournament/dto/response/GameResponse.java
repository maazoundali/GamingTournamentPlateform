package com.tournament.dto.response;

import com.tournament.entity.Game;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class GameResponse {

    private Long id;
    private String name;
    private String genre;
    private String description;
    private String coverUrl;
    private int tournamentCount;
    private LocalDateTime createdAt;

    public static GameResponse from(Game game) {
        GameResponse dto = new GameResponse();
        dto.setId(game.getId());
        dto.setName(game.getName());
        dto.setGenre(game.getGenre());
        dto.setDescription(game.getDescription());
        dto.setCoverUrl(game.getCoverUrl());
        dto.setTournamentCount(game.getTournaments().size());
        dto.setCreatedAt(game.getCreatedAt());
        return dto;
    }
}