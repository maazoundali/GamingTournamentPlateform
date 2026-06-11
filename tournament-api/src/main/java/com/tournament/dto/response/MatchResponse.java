package com.tournament.dto.response;

import com.tournament.entity.Match;
import com.tournament.enums.MatchStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MatchResponse {

    private Long id;
    private Long tournamentId;
    private String tournamentName;
    private Integer round;

    private Long team1Id;
    private String team1Name;
    private String team1Tag;

    private Long team2Id;
    private String team2Name;
    private String team2Tag;

    private Long winnerTeamId;
    private String winnerTeamName;

    private Integer scoreTeam1;
    private Integer scoreTeam2;
    private MatchStatus status;
    private LocalDateTime scheduledAt;
    private LocalDateTime playedAt;

    public static MatchResponse from(Match match) {
        MatchResponse dto = new MatchResponse();
        dto.setId(match.getId());
        dto.setTournamentId(match.getTournament().getId());
        dto.setTournamentName(match.getTournament().getName());
        dto.setRound(match.getRound());

        dto.setTeam1Id(match.getTeam1().getId());
        dto.setTeam1Name(match.getTeam1().getName());
        dto.setTeam1Tag(match.getTeam1().getTag());

        dto.setTeam2Id(match.getTeam2().getId());
        dto.setTeam2Name(match.getTeam2().getName());
        dto.setTeam2Tag(match.getTeam2().getTag());

        if (match.getWinnerTeam() != null) {
            dto.setWinnerTeamId(match.getWinnerTeam().getId());
            dto.setWinnerTeamName(match.getWinnerTeam().getName());
        }

        dto.setScoreTeam1(match.getScoreTeam1());
        dto.setScoreTeam2(match.getScoreTeam2());
        dto.setStatus(match.getStatus());
        dto.setScheduledAt(match.getScheduledAt());
        dto.setPlayedAt(match.getPlayedAt());
        return dto;
    }
}