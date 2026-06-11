import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Player, PlayerRanking, PlayerSuggestion } from '../../shared/models/player.model';
import { Tournament } from '../../shared/models/tournament.model';

export interface UpdateProfileRequest {
  nickname: string;
  country?: string;
  avatarUrl?: string;
  gender?:   string;    // ← add
  age?:      number;
}

@Injectable({ providedIn: 'root' })
export class PlayerService {
  private api = `${environment.apiUrl}/players`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Player[]> {
    return this.http.get<Player[]>(this.api);
  }

  getById(id: number): Observable<Player> {
    return this.http.get<Player>(`${this.api}/${id}`);
  }

  getMyProfile(): Observable<Player> {
    return this.http.get<Player>(`${this.api}/me`);
  }

  getMyTournaments(): Observable<Tournament[]> {
    return this.http.get<Tournament[]>(`${this.api}/me/tournaments`);
  }

  getLeaderboard(): Observable<PlayerRanking[]> {
    return this.http.get<PlayerRanking[]>(`${this.api}/leaderboard`);
  }

  updateMyProfile(request: UpdateProfileRequest): Observable<Player> {
    return this.http.put<Player>(`${this.api}/me`, request);
  }

  search(q: string): Observable<PlayerSuggestion[]> {
    return this.http.get<PlayerSuggestion[]>(`${this.api}/search`, { params: { q } });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${id}`);
  }
}