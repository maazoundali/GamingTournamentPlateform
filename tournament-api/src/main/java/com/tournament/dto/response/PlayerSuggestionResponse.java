package com.tournament.dto.response;

import com.tournament.entity.Player;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlayerSuggestionResponse {
    private Long   id;
    private String username;
    private String nickname;

    public static PlayerSuggestionResponse from(Player p) {
        return new PlayerSuggestionResponse(p.getId(), p.getUsername(), p.getNickname());
    }
}
