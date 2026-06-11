package com.tournament.dto.response;

import com.tournament.entity.Team;
import com.tournament.enums.TeamStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class TeamResponse {

    private Long id;
    private String name;
    private String tag;
    private String logoUrl;
    private Long tournamentId;
    private String tournamentName;
    private Long captainId;
    private String captainNickname;
    private TeamStatus status;
    private int teamSize;
    private int acceptedMemberCount;
    private List<TeamMemberResponse> members;
    private LocalDateTime createdAt;

    public static TeamResponse from(Team team) {
        TeamResponse dto = new TeamResponse();
        dto.setId(team.getId());
        dto.setName(team.getName());
        dto.setTag(team.getTag());
        dto.setLogoUrl(team.getLogoUrl());
        dto.setTournamentId(team.getTournament().getId());
        dto.setTournamentName(team.getTournament().getName());
        dto.setCaptainId(team.getCaptain().getId());
        dto.setCaptainNickname(team.getCaptain().getNickname());
        dto.setStatus(team.getStatus());
        dto.setTeamSize(team.getTournament().getTeamSize());
        dto.setAcceptedMemberCount(team.getAcceptedMemberCount());
        dto.setMembers(
            team.getMembers().stream()
                .map(TeamMemberResponse::from)
                .toList()
        );
        dto.setCreatedAt(team.getCreatedAt());
        return dto;
    }
}