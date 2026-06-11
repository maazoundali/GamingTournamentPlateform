package com.tournament.service;

import com.tournament.dto.request.InviteRequest;
import com.tournament.dto.request.TeamRequest;
import com.tournament.dto.response.TeamResponse;
import com.tournament.entity.*;
import com.tournament.enums.*;
import com.tournament.exception.BusinessException;
import com.tournament.exception.ResourceNotFoundException;
import com.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ParticipationRepository participationRepository;
    private final TournamentRepository tournamentRepository;
    private final PlayerRepository playerRepository;
    private final NotificationService notificationService;

    // ── Create Team (captain creates and auto-joins) ───────

    @Transactional
    public TeamResponse createTeam(Long tournamentId,
                                    TeamRequest request,
                                    Long captainId) {

        Tournament tournament = findTournament(tournamentId);
        Player captain = findPlayer(captainId);

        // Guards
        if (tournament.getStatus() != TournamentStatus.UPCOMING)
            throw new BusinessException("Team registration is closed for this tournament.");

        if (tournament.isFull())
            throw new BusinessException("Tournament has reached its maximum team capacity.");

        if (teamRepository.existsByNameAndTournamentId(request.getName(), tournamentId))
            throw new BusinessException("Team name already taken in this tournament.");

        // Captain cannot be in another team in same tournament
        if (teamMemberRepository.existsAcceptedMemberInTournament(captainId, tournamentId))
            throw new BusinessException("You are already in a team for this tournament.");

        // Build team
        Team team = Team.builder()
                .name(request.getName())
                .tag(request.getTag())
                .logoUrl(request.getLogoUrl())
                .tournament(tournament)
                .captain(captain)
                .status(TeamStatus.FORMING)
                .build();

        Team saved = teamRepository.save(team);

        // Captain auto-joins as ACCEPTED CAPTAIN
        TeamMember captainMember = TeamMember.builder()
                .team(saved)
                .player(captain)
                .role(TeamRole.CAPTAIN)
                .invitationStatus(InvitationStatus.ACCEPTED)
                .build();
        teamMemberRepository.save(captainMember);

        // For solo tournaments (teamSize=1), team is immediately READY
        if (tournament.getTeamSize() == 1) {
            markTeamReady(saved, tournament);
        }

        return TeamResponse.from(teamRepository.findById(saved.getId()).get());
    }
    // ── Get all teams a player is part of ─────────────────

    @Transactional(readOnly = true)
    public List<TeamResponse> getPlayerTeams(Long playerId) {
        return teamMemberRepository
                .findByPlayerIdWithTeamDetails(playerId)
                .stream()
                .map(tm -> TeamResponse.from(tm.getTeam()))
                .toList();
    }

    // ── Invite Player ──────────────────────────────────────

    @Transactional
    public TeamResponse invitePlayer(Long teamId,
                                      InviteRequest request,
                                      Long captainId) {
        Team team = findTeam(teamId);
        Tournament tournament = team.getTournament();

        // Only captain can invite
        if (!team.getCaptain().getId().equals(captainId))
            throw new BusinessException("Only the team captain can invite players.");

        if (tournament.getStatus() != TournamentStatus.UPCOMING)
            throw new BusinessException("Tournament registrations are closed.");

        if (team.getStatus() == TeamStatus.READY)
            throw new BusinessException("Team roster is already full.");

        long activeCount = team.getMembers().stream()
                .filter(m -> m.getInvitationStatus() == InvitationStatus.ACCEPTED
                          || m.getInvitationStatus() == InvitationStatus.PENDING)
                .count();
        if (activeCount >= tournament.getTeamSize())
            throw new BusinessException(
                "Team already has enough pending/accepted invitations for all slots.");

        // Find player by username
        Player player = playerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Player not found: " + request.getUsername()));

        // Cannot invite yourself
        if (player.getId().equals(captainId))
            throw new BusinessException("You are already in the team as captain.");

        // Already a member?
        if (teamMemberRepository.findByTeamIdAndPlayerId(teamId, player.getId()).isPresent())
            throw new BusinessException("Player already invited or in this team.");

        // Already in another team for this tournament?
        if (teamMemberRepository.existsAcceptedMemberInTournament(
                player.getId(), tournament.getId()))
            throw new BusinessException(
                player.getNickname() + " is already in another team for this tournament.");

        // Create pending invitation
        TeamMember invitation = TeamMember.builder()
                .team(team)
                .player(player)
                .role(TeamRole.MEMBER)
                .invitationStatus(InvitationStatus.PENDING)
                .build();
        teamMemberRepository.save(invitation);

        return TeamResponse.from(teamRepository.findById(teamId).get());
    }

    // ── Accept Invitation ──────────────────────────────────

    @Transactional
    public TeamResponse acceptInvitation(Long teamId, Long playerId) {
        Team team = findTeam(teamId);
        Tournament tournament = team.getTournament();

        TeamMember member = teamMemberRepository
                .findByTeamIdAndPlayerId(teamId, playerId)
                .orElseThrow(() -> new BusinessException(
                        "No pending invitation found for this team."));

        if (member.getInvitationStatus() != InvitationStatus.PENDING)
            throw new BusinessException("Invitation is no longer pending.");

        // Accept
        member.setInvitationStatus(InvitationStatus.ACCEPTED);
        teamMemberRepository.save(member);

        // Check if team is now full → mark READY
        team = teamRepository.findById(teamId).get();
        if (team.isFull(tournament.getTeamSize())) {
            markTeamReady(team, tournament);
        }

        return TeamResponse.from(teamRepository.findById(teamId).get());
    }

    // ── Decline Invitation ─────────────────────────────────

    @Transactional
    public void declineInvitation(Long teamId, Long playerId) {
        TeamMember member = teamMemberRepository
                .findByTeamIdAndPlayerId(teamId, playerId)
                .orElseThrow(() -> new BusinessException("No invitation found."));

        if (member.getInvitationStatus() != InvitationStatus.PENDING)
            throw new BusinessException("Invitation is no longer pending.");

        member.setInvitationStatus(InvitationStatus.DECLINED);
        teamMemberRepository.save(member);
    }

    // ── Leave Team ─────────────────────────────────────────

    @Transactional
    public void leaveTeam(Long teamId, Long playerId) {
        Team team = findTeam(teamId);

        if (team.getCaptain().getId().equals(playerId))
            throw new BusinessException(
                "Captain cannot leave. Disband the team or transfer captaincy.");

        if (team.getTournament().getStatus() != TournamentStatus.UPCOMING)
            throw new BusinessException("Cannot leave team after the tournament has started.");

        TeamMember member = teamMemberRepository
                .findByTeamIdAndPlayerId(teamId, playerId)
                .orElseThrow(() -> new BusinessException("You are not in this team."));

        teamMemberRepository.delete(member);

        // If team was READY (full), dropping a member opens a slot → back to FORMING
        if (team.getStatus() == TeamStatus.READY) {
            team.setStatus(TeamStatus.FORMING);
            teamRepository.save(team);
        }
    }

    // ── Disband Team ───────────────────────────────────────

    @Transactional
    public void disbandTeam(Long teamId, Long requesterId, boolean isAdmin) {
        Team team = findTeam(teamId);

        if (!isAdmin && !team.getCaptain().getId().equals(requesterId))
            throw new BusinessException("Only the captain or an admin can disband the team.");

        if (team.getTournament().getStatus() != TournamentStatus.UPCOMING)
            throw new BusinessException("Cannot disband a team after the tournament has started.");

        // Delete participation if exists
        participationRepository.findByTeamIdAndTournamentId(
                teamId, team.getTournament().getId())
                .ifPresent(participationRepository::delete);

        teamRepository.delete(team);
    }
    // ── Kick a member ──────────────────────────────────────

@Transactional
public TeamResponse kickMember(Long teamId, Long targetPlayerId,
                                Long captainId) {
    Team team = findTeam(teamId);

    if (!team.getCaptain().getId().equals(captainId))
        throw new BusinessException("Only the captain can kick members.");

    if (targetPlayerId.equals(captainId))
        throw new BusinessException("You cannot kick yourself.");

    // ← REMOVED tournament status check
    // Captains can manage roster at any time

    TeamMember member = teamMemberRepository
            .findByTeamIdAndPlayerId(teamId, targetPlayerId)
            .orElseThrow(() ->
                new BusinessException("Player is not in this team."));

    teamMemberRepository.delete(member);

    // Reload and return updated team
    return TeamResponse.from(teamRepository.findById(teamId).get());
}

// ── Set member as substitute ───────────────────────────

@Transactional
public TeamResponse setSubstitute(Long teamId, Long targetPlayerId,
                                   Long captainId) {
    Team team = findTeam(teamId);

    if (!team.getCaptain().getId().equals(captainId))
        throw new BusinessException("Only the captain can change roles.");

    if (targetPlayerId.equals(captainId))
        throw new BusinessException("Cannot change captain's own role.");

    TeamMember member = teamMemberRepository
            .findByTeamIdAndPlayerId(teamId, targetPlayerId)
            .orElseThrow(() ->
                new BusinessException("Player not found in team."));

    member.setRole(TeamRole.SUBSTITUTE);
    teamMemberRepository.save(member);

    notificationService.create(
        targetPlayerId,
        "You have been set as a substitute in team \"" + team.getName() + "\".",
        teamId
    );

    return TeamResponse.from(teamRepository.findById(teamId).get());
}

// ── Promote substitute to member ──────────────────────

@Transactional
public TeamResponse promoteMember(Long teamId, Long targetPlayerId,
                                   Long captainId) {
    Team team = findTeam(teamId);

    if (!team.getCaptain().getId().equals(captainId))
        throw new BusinessException("Only the captain can promote members.");

    TeamMember member = teamMemberRepository
            .findByTeamIdAndPlayerId(teamId, targetPlayerId)
            .orElseThrow(() ->
                new BusinessException("Player not found in team."));

    if (member.getRole() != TeamRole.SUBSTITUTE)
        throw new BusinessException("Player is not a substitute.");

    member.setRole(TeamRole.MEMBER);
    teamMemberRepository.save(member);

    notificationService.create(
        targetPlayerId,
        "You have been promoted to full member in team \"" + team.getName() + "\".",
        teamId
    );

    return TeamResponse.from(teamRepository.findById(teamId).get());
}

    // ── Get Team ───────────────────────────────────────────

    @Transactional(readOnly = true)
    public TeamResponse getTeamById(Long teamId) {
        return TeamResponse.from(findTeam(teamId));
    }

    // ── Get All Teams for Tournament ───────────────────────

    @Transactional(readOnly = true)
    public List<TeamResponse> getTournamentTeams(Long tournamentId) {
        return teamRepository.findByTournamentId(tournamentId)
                .stream()
                .map(TeamResponse::from)
                .toList();
    }

    // ── Get Ready Teams ────────────────────────────────────

    @Transactional(readOnly = true)
    public List<TeamResponse> getReadyTeams(Long tournamentId) {
        return teamRepository.findByTournamentIdAndStatus(
                        tournamentId, TeamStatus.READY)
                .stream()
                .map(TeamResponse::from)
                .toList();
    }

    // ── Get Player Invitations ─────────────────────────────

    @Transactional(readOnly = true)
    public List<TeamResponse> getPlayerInvitations(Long playerId) {
        return teamMemberRepository.findPendingInvitationsByPlayerId(playerId)
                .stream()
                .map(tm -> TeamResponse.from(tm.getTeam()))
                .toList();
    }

    // ── Private Helpers ────────────────────────────────────

    private void markTeamReady(Team team, Tournament tournament) {
        team.setStatus(TeamStatus.READY);
        teamRepository.save(team);

        // Create Participation for this team if not already exists
        if (!participationRepository.existsByTeamIdAndTournamentId(
                team.getId(), tournament.getId())) {
            Participation p = Participation.builder()
                    .team(team)
                    .tournament(tournament)
                    .status(ParticipationStatus.REGISTERED)
                    .points(0)
                    .wins(0)
                    .losses(0)
                    .build();
            participationRepository.save(p);
        }
    }

    public Team findTeam(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));
    }

    private Tournament findTournament(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament", id));
    }

    private Player findPlayer(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player", id));
    }
}