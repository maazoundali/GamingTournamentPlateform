export type MatchStatus =
  'SCHEDULED' | 'ONGOING' | 'COMPLETED' | 'CANCELLED';

export interface Match {
  id: number;
  tournamentId: number;
  tournamentName: string;
  round: number;
  team1Id: number;
  team1Name: string;
  team1Tag?: string;
  team2Id: number;
  team2Name: string;
  team2Tag?: string;
  winnerTeamId?: number;
  winnerTeamName?: string;
  scoreTeam1?: number;
  scoreTeam2?: number;
  status: MatchStatus;
  scheduledAt?: string;
  playedAt?: string;
}

export interface MatchResultRequest {
  scoreTeam1: number;
  scoreTeam2: number;
  winnerTeamId?: number;
}