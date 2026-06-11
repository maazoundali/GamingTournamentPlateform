export interface Ranking {
  position: number;
  teamId: number;
  teamName: string;
  teamTag?: string;
  memberNicknames: string[];
  points: number;
  wins: number;
  losses: number;
  status: string;
}