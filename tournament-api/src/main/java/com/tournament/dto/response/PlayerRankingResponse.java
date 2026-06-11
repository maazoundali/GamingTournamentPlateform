package com.tournament.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlayerRankingResponse {

    private Integer position;
    private Long playerId;
    private String nickname;
    private String country;
    private Integer points;
    private Integer wins;
}