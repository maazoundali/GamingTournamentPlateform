package com.tournament.service;

import com.tournament.dto.response.PlayerRankingResponse;
import com.tournament.dto.response.RankingResponse;
import com.tournament.entity.Participation;
import com.tournament.repository.ParticipationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RankingService {

    private final ParticipationRepository participationRepository;

    // ── Tournament Ranking (team-based) ────────────────────

    @Transactional(readOnly = true)
    public List<RankingResponse> getTournamentRanking(Long tournamentId) {
        List<Participation> ranked =
                participationRepository.findRankedByTournamentId(tournamentId);

        List<RankingResponse> result = new ArrayList<>();
        for (int i = 0; i < ranked.size(); i++) {
            result.add(RankingResponse.from(ranked.get(i), i + 1));
        }
        return result;
    }

    // ── Global Leaderboard (player-based) ─────────────────

    @Transactional(readOnly = true)
    public List<PlayerRankingResponse> getGlobalLeaderboard() {
        List<Object[]> rows = participationRepository.findGlobalLeaderboard();
        List<PlayerRankingResponse> result = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            PlayerRankingResponse dto = new PlayerRankingResponse();
            dto.setPosition(i + 1);
            dto.setPlayerId(((Number) row[0]).longValue());
            dto.setNickname((String) row[1]);
            dto.setPoints(((Number) row[2]).intValue());
            dto.setWins(((Number) row[3]).intValue());
            result.add(dto);
        }
        return result;
    }
}