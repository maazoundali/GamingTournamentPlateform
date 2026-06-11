export type TournamentStatus =
  'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'CANCELLED';

export type TournamentFormat =
  'SOLO' | 'DUO' | 'TRIO' | 'SQUAD';

export interface Tournament {
  id: number;
  name: string;
  description?: string;
  gameName: string;
  organizer: string; 
  status: TournamentStatus;
  format: TournamentFormat;
  teamSize: number;
  maxTeams: number;
  currentTeams: number;
  startDate: string;
  endDate?: string;
  createdAt: string;
}

export interface TournamentRequest {
  name: string;
  description?: string;
  gameId: number;
  format: TournamentFormat;
  teamSize: number;
  maxTeams: number;
  startDate: string;
  endDate?: string;
  organizer?: string; 
}