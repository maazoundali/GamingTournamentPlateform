import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PlayerRanking } from '../../shared/models/player.model';

export interface AdminStats {
  totalPlayers: number;
  totalTournaments: number;
  activeTournaments: number;
  completedTournaments: number;
  upcomingTournaments: number;
  totalMatchesPlayed: number;
  scheduledMatches: number;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private api = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient) {}

  getStats(): Observable<AdminStats> {
    return this.http.get<AdminStats>(`${this.api}/stats`);
  }

  getLeaderboard(): Observable<PlayerRanking[]> {
    return this.http.get<PlayerRanking[]>(`${this.api}/leaderboard`);
  }
}