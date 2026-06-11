package com.tournament.service;

import com.tournament.dto.request.MatchResultRequest;
import com.tournament.dto.response.MatchResponse;
import com.tournament.entity.*;
import com.tournament.enums.*;
import com.tournament.exception.BusinessException;
import com.tournament.exception.ResourceNotFoundException;
import com.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);

    private final MatchRepository matchRepository;
    private final ParticipationRepository participationRepository;
    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final TournamentService tournamentService;

    // ── Get Matches ────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<MatchResponse> getTournamentMatches(Long tournamentId) {
        return matchRepository.findByTournamentId(tournamentId)
                .stream().map(MatchResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> getMatchesByRound(Long tournamentId, Integer round) {
        return matchRepository.findByTournamentIdAndRound(tournamentId, round)
                .stream().map(MatchResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MatchResponse getMatchById(Long matchId) {
        return MatchResponse.from(findById(matchId));
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> getPlayerMatches(Long playerId) {
        return matchRepository.findByPlayerId(playerId)
                .stream().map(MatchResponse::from).toList();
    }

    // ── Generate First Round ───────────────────────────────

    @Transactional
    public List<MatchResponse> generateFirstRound(Long tournamentId) {
        Tournament tournament = tournamentService.findById(tournamentId);

        if (tournament.getStatus() != TournamentStatus.UPCOMING)
            throw new BusinessException(
                "Matches can only be generated for UPCOMING tournaments.");

        if (!matchRepository.findByTournamentId(tournamentId).isEmpty())
            throw new BusinessException("Matches already generated for this tournament.");

        // Only READY teams participate
        List<Team> readyTeams = teamRepository.findByTournamentIdAndStatus(
                tournamentId, TeamStatus.READY);

        if (readyTeams.size() < 2)
            throw new BusinessException(
                "At least 2 READY teams are required to generate matches. " +
                "Currently READY: " + readyTeams.size());

        // Shuffle for random seeding
        Collections.shuffle(readyTeams);

        List<Match> matches = new ArrayList<>();
        for (int i = 0; i + 1 < readyTeams.size(); i += 2) {
            Match match = Match.builder()
                    .tournament(tournament)
                    .team1(readyTeams.get(i))
                    .team2(readyTeams.get(i + 1))
                    .round(1)
                    .status(MatchStatus.SCHEDULED)
                    .scheduledAt(LocalDateTime.now())
                    .build();
            matches.add(matchRepository.save(match));
        }

        // Bye for odd number of teams
        if (readyTeams.size() % 2 != 0) {
            grantBye(readyTeams.get(readyTeams.size() - 1), tournament);
        }

        // Move tournament to ONGOING
        tournament.setStatus(TournamentStatus.ONGOING);
        tournamentRepository.save(tournament);

        return matches.stream().map(MatchResponse::from).toList();
    }

    // ── Submit Match Result ────────────────────────────────

    @Transactional
    public MatchResponse submitResult(Long matchId, MatchResultRequest request) {
        Match match = findById(matchId);

        if (match.getStatus() == MatchStatus.COMPLETED)
            throw new BusinessException("Match result already submitted.");
        if (match.getStatus() == MatchStatus.CANCELLED)
            throw new BusinessException("Cannot submit result for a cancelled match.");

        match.setScoreTeam1(request.getScoreTeam1());
        match.setScoreTeam2(request.getScoreTeam2());
        match.setPlayedAt(LocalDateTime.now());
        match.setStatus(MatchStatus.COMPLETED);

        Tournament tournament = match.getTournament();

        if (request.getScoreTeam1() > request.getScoreTeam2()) {
            resolveWinner(match, match.getTeam1(), match.getTeam2(), tournament);

        } else if (request.getScoreTeam2() > request.getScoreTeam1()) {
            resolveWinner(match, match.getTeam2(), match.getTeam1(), tournament);

        } else {
            // Draw — admin must supply winnerTeamId
            if (request.getWinnerTeamId() == null)
                throw new BusinessException(
                    "Scores are equal. Specify winnerTeamId to resolve the draw. " +
                    "team1Id=" + match.getTeam1().getId() +
                    ", team2Id=" + match.getTeam2().getId());

            Long wId = request.getWinnerTeamId();
            if (wId.equals(match.getTeam1().getId())) {
                resolveWinner(match, match.getTeam1(), match.getTeam2(), tournament);
            } else if (wId.equals(match.getTeam2().getId())) {
                resolveWinner(match, match.getTeam2(), match.getTeam1(), tournament);
            } else {
                throw new BusinessException(
                    "Invalid winnerTeamId. Must be " +
                    match.getTeam1().getId() + " or " + match.getTeam2().getId());
            }
        }

        Match saved = matchRepository.save(match);
        log.info("Match result submitted: matchId={}, score={}:{}, tournamentId={}",
                matchId, request.getScoreTeam1(), request.getScoreTeam2(), tournament.getId());
        checkAndGenerateNextRound(tournament, match.getRound());
        return MatchResponse.from(saved);
    }

    // ── Generate Next Round ────────────────────────────────

    @Transactional
    public List<MatchResponse> generateNextRound(Long tournamentId) {
        Tournament tournament = tournamentService.findById(tournamentId);

        Integer currentRound = matchRepository.findMaxRoundByTournamentId(tournamentId);
        if (currentRound == null)
            throw new BusinessException("No matches found. Generate round 1 first.");

        long uncompleted = matchRepository
                .countUncompletedMatchesInRound(tournamentId, currentRound);
        if (uncompleted > 0)
            throw new BusinessException(
                "Cannot generate next round: " + uncompleted +
                " match(es) still pending in round " + currentRound + ".");

        List<Match> currentMatches = matchRepository
                .findByTournamentIdAndRound(tournamentId, currentRound);

        List<Team> winners = currentMatches.stream()
                .filter(m -> m.getWinnerTeam() != null)
                .map(Match::getWinnerTeam)
                .toList();

        if (winners.isEmpty())
            throw new BusinessException("No winners found in round " + currentRound + ".");

        // Tournament champion — only 1 team left
        if (winners.size() == 1) {
            finalizeTournament(tournament, winners.get(0));
            return List.of();
        }

        int nextRound = currentRound + 1;
        List<Match> nextMatches = new ArrayList<>();

        for (int i = 0; i + 1 < winners.size(); i += 2) {
            Match match = Match.builder()
                    .tournament(tournament)
                    .team1(winners.get(i))
                    .team2(winners.get(i + 1))
                    .round(nextRound)
                    .status(MatchStatus.SCHEDULED)
                    .scheduledAt(LocalDateTime.now())
                    .build();
            nextMatches.add(matchRepository.save(match));
        }

        if (winners.size() % 2 != 0)
            grantBye(winners.get(winners.size() - 1), tournament);

        return nextMatches.stream().map(MatchResponse::from).toList();
    }

    // ── Private Helpers ────────────────────────────────────

    private void resolveWinner(Match match, Team winner,
                                Team loser, Tournament tournament) {
        match.setWinnerTeam(winner);
        updateParticipation(winner, tournament, true);
        updateParticipation(loser, tournament, false);

        // Mark loser team as ELIMINATED
        loser.setStatus(TeamStatus.ELIMINATED);
        teamRepository.save(loser);
    }

    private void updateParticipation(Team team, Tournament tournament, boolean won) {
        participationRepository
            .findByTeamIdAndTournamentId(team.getId(), tournament.getId())
            .ifPresent(p -> {
                if (won) p.addWin();
                else {
                    p.addLoss();
                    p.setStatus(ParticipationStatus.ELIMINATED);
                }
                participationRepository.save(p);
            });
    }

    private void grantBye(Team team, Tournament tournament) {
        participationRepository
            .findByTeamIdAndTournamentId(team.getId(), tournament.getId())
            .ifPresent(p -> {
                p.addWin();
                participationRepository.save(p);
            });
    }

    private void finalizeTournament(Tournament tournament, Team champion) {
        // Mark champion
        participationRepository
            .findByTeamIdAndTournamentId(champion.getId(), tournament.getId())
            .ifPresent(p -> {
                p.setStatus(ParticipationStatus.WINNER);
                participationRepository.save(p);
            });

        champion.setStatus(TeamStatus.WINNER);
        teamRepository.save(champion);

        tournament.setStatus(TournamentStatus.COMPLETED);
        tournamentRepository.save(tournament);
    }

    private void checkAndGenerateNextRound(Tournament tournament, Integer round) {
        long uncompleted = matchRepository
                .countUncompletedMatchesInRound(tournament.getId(), round);
        if (uncompleted == 0) {
            try {
                generateNextRound(tournament.getId());
                log.info("Auto-generated next round for tournamentId={}", tournament.getId());
            } catch (BusinessException e) {
                log.info("Tournament id={} completed — no further rounds to generate: {}", tournament.getId(), e.getMessage());
            }
        }
    }

    private Match findById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match", id));
    }
}