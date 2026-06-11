package com.tournament.dto.response;

import com.tournament.entity.Tournament;
import com.tournament.enums.TournamentFormat;
import com.tournament.enums.TournamentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class TournamentResponse {

    private Long id;
    private String name;
    private String description;
    private String gameName;
    private String organizer; 
    private TournamentStatus status;
    private TournamentFormat format;
    private Integer teamSize;
    private Integer maxTeams;
    private Integer currentTeams;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;

    public static TournamentResponse from(Tournament t) {
        TournamentResponse dto = new TournamentResponse();
        dto.setId(t.getId());
        dto.setName(t.getName());
        dto.setDescription(t.getDescription());
        dto.setGameName(t.getGame().getName());
        dto.setOrganizer(
        t.getOrganizer() != null && !t.getOrganizer().isBlank()
            ? t.getOrganizer()
            : t.getAdmin().getUsername()
        );
        dto.setStatus(t.getStatus());
        dto.setFormat(t.getFormat());
        dto.setTeamSize(t.getTeamSize());
        dto.setMaxTeams(t.getMaxTeams());
        dto.setCurrentTeams(t.getTeams().size());
        dto.setStartDate(t.getStartDate());
        dto.setEndDate(t.getEndDate());
        dto.setCreatedAt(t.getCreatedAt());
        return dto;
    }
}