package com.tournament.dto.response;

import com.tournament.entity.Participation;
import com.tournament.enums.InvitationStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RankingResponse {

    private Integer position;
    private Long teamId;
    private String teamName;
    private String teamTag;
    private List<String> memberNicknames;
    private Integer points;
    private Integer wins;
    private Integer losses;
    private String status;

    public static RankingResponse from(Participation p, int position) {
        RankingResponse dto = new RankingResponse();
        dto.setPosition(position);
        dto.setTeamId(p.getTeam().getId());
        dto.setTeamName(p.getTeam().getName());
        dto.setTeamTag(p.getTeam().getTag());
        dto.setMemberNicknames(
            p.getTeam().getMembers().stream()
                .filter(m -> m.getInvitationStatus() == InvitationStatus.ACCEPTED)
                .map(m -> m.getPlayer().getNickname())
                .toList()
        );
        dto.setPoints(p.getPoints());
        dto.setWins(p.getWins());
        dto.setLosses(p.getLosses());
        dto.setStatus(p.getStatus().name());
        return dto;
    }
}