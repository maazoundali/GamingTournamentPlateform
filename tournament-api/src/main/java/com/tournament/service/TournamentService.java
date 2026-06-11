package com.tournament.service;

import com.tournament.dto.request.TournamentRequest;
import com.tournament.dto.response.TournamentResponse;
import com.tournament.entity.*;
import com.tournament.enums.TournamentStatus;
import com.tournament.exception.BusinessException;
import com.tournament.exception.ResourceNotFoundException;
import com.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TournamentService {

    private static final Logger log = LoggerFactory.getLogger(TournamentService.class);

    private final TournamentRepository tournamentRepository;
    private final AdminRepository adminRepository;
    private final GameService gameService;

    // ── Get All ────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<TournamentResponse> getAllTournaments() {
        return tournamentRepository.findAll()
                .stream()
                .map(TournamentResponse::from)
                .toList();
    }

    // ── Get by Status ──────────────────────────────────────

    @Transactional(readOnly = true)
    public List<TournamentResponse> getTournamentsByStatus(TournamentStatus status) {
        return tournamentRepository.findByStatus(status)
                .stream()
                .map(TournamentResponse::from)
                .toList();
    }

    // ── Get One ────────────────────────────────────────────

    @Transactional(readOnly = true)
    public TournamentResponse getTournamentById(Long id) {
        return TournamentResponse.from(findById(id));
    }

    // ── Get Player's Tournaments (via team membership) ─────

    @Transactional(readOnly = true)
    public List<TournamentResponse> getPlayerTournaments(Long playerId) {
        return tournamentRepository.findTournamentsByPlayerId(playerId)
                .stream()
                .map(TournamentResponse::from)
                .toList();
    }

    // ── Create ─────────────────────────────────────────────

    @Transactional
    public TournamentResponse createTournament(TournamentRequest request,
                                                Long adminId) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin", adminId));

        Game game = gameService.findById(request.getGameId());

        if (tournamentRepository.existsByName(request.getName()))
            throw new BusinessException(
                "Tournament name already exists: " + request.getName());

        // Derive teamSize from format if not explicitly set
        int teamSize = resolveTeamSize(request);

        Tournament tournament = Tournament.builder()
                .name(request.getName())
                .description(request.getDescription())
                .game(game)
                .admin(admin)
                .organizer(request.getOrganizer()) 
                .format(request.getFormat())
                .teamSize(teamSize)
                .maxTeams(request.getMaxTeams())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(TournamentStatus.UPCOMING)
                .build();

        TournamentResponse response = TournamentResponse.from(tournamentRepository.save(tournament));
        log.info("Tournament created: id={}, name='{}', adminId={}", response.getId(), response.getName(), adminId);
        return response;
    }

    // ── Update ─────────────────────────────────────────────

    @Transactional
    public TournamentResponse updateTournament(Long id, TournamentRequest request) {
        Tournament tournament = findById(id);

        if (tournament.getStatus() == TournamentStatus.COMPLETED)
            throw new BusinessException("Cannot update a completed tournament.");

        if (tournament.getStatus() == TournamentStatus.ONGOING)
            throw new BusinessException("Cannot update an ongoing tournament.");

        Game game = gameService.findById(request.getGameId());

        tournament.setName(request.getName());
        tournament.setDescription(request.getDescription());
        tournament.setGame(game);
        tournament.setOrganizer(request.getOrganizer()); 
        tournament.setFormat(request.getFormat());
        tournament.setTeamSize(resolveTeamSize(request));
        tournament.setMaxTeams(request.getMaxTeams());
        tournament.setStartDate(request.getStartDate());
        tournament.setEndDate(request.getEndDate());

        return TournamentResponse.from(tournamentRepository.save(tournament));
    }

    // ── Delete ─────────────────────────────────────────────

    @Transactional
    public void deleteTournament(Long id) {
        Tournament tournament = findById(id);

        if (tournament.getStatus() == TournamentStatus.ONGOING)
            throw new BusinessException("Cannot delete an ongoing tournament.");

        tournamentRepository.delete(tournament);
        log.info("Tournament deleted: id={}, name='{}'", id, tournament.getName());
    }

    // ── Status Management ──────────────────────────────────

    @Transactional
    public TournamentResponse updateStatus(Long id, TournamentStatus newStatus) {
        Tournament tournament = findById(id);
        TournamentStatus previous = tournament.getStatus();
        validateStatusTransition(previous, newStatus);
        tournament.setStatus(newStatus);
        TournamentResponse response = TournamentResponse.from(tournamentRepository.save(tournament));
        log.info("Tournament status changed: id={}, {} -> {}", id, previous, newStatus);
        return response;
    }

    private void validateStatusTransition(TournamentStatus current,
                                           TournamentStatus next) {
        boolean valid = switch (current) {
            case UPCOMING  -> next == TournamentStatus.ONGOING
                           || next == TournamentStatus.CANCELLED;
            case ONGOING   -> next == TournamentStatus.COMPLETED
                           || next == TournamentStatus.CANCELLED;
            case COMPLETED -> false;
            case CANCELLED -> false;
        };

        if (!valid)
            throw new BusinessException(
                "Invalid status transition: " + current + " → " + next);
    }

    // ── Helper — derive teamSize from format ───────────────

    private int resolveTeamSize(TournamentRequest request) {
        return switch (request.getFormat()) {
            case SOLO  -> 1;
            case DUO   -> 2;
            case TRIO  -> 3;
            case SQUAD -> 5;
        };
    }

    // ── Internal helper (used by other services) ───────────

    public Tournament findById(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Tournament", id));
    }
}