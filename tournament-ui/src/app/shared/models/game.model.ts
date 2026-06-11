export interface Game {
  id: number;
  name: string;
  genre?: string;
  description?: string;
  coverUrl?: string;
  tournamentCount: number;
  createdAt: string;
}

export interface GameRequest {
  name: string;
  genre?: string;
  description?: string;
  coverUrl?: string;
}