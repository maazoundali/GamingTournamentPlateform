package com.tournament.dto.response;

import com.tournament.entity.TeamMember;
import com.tournament.enums.InvitationStatus;
import com.tournament.enums.TeamRole;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamMemberResponse {

    private Long playerId;
    private String username;
    private String nickname;
    private String country;
    private TeamRole role;
    private InvitationStatus invitationStatus;

    public static TeamMemberResponse from(TeamMember tm) {
        TeamMemberResponse dto = new TeamMemberResponse();
        dto.setPlayerId(tm.getPlayer().getId());
        dto.setUsername(tm.getPlayer().getUsername());
        dto.setNickname(tm.getPlayer().getNickname());
        dto.setCountry(tm.getPlayer().getCountry());
        dto.setRole(tm.getRole());
        dto.setInvitationStatus(tm.getInvitationStatus());
        return dto;
    }
}