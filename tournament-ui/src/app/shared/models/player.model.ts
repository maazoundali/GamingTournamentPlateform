export interface Player {
  id: number;
  username: string;
  email: string;
  nickname: string;
  country?: string;
  gender?: string;       // ← new
  age?: number;  
  avatarUrl?: string;
  globalScore: number;
  globalRank: number;
  createdAt: string;
}

export interface PlayerSuggestion {
  id: number;
  username: string;
  nickname: string;
}

export interface PlayerRanking {
  position: number;
  playerId: number;
  nickname: string;
  country?: string;
  points: number;
  wins: number;
}