import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  Tournament,
  TournamentRequest,
  TournamentStatus
} from '../../shared/models/tournament.model';
import { Match } from '../../shared/models/match.model';
import { Ranking } from '../../shared/models/ranking.model';
import { Team } from '../../shared/models/team.model';

@Injectable({ providedIn: 'root' })
export class TournamentService {
  private api = `${environment.apiUrl}/tournaments`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Tournament[]> {
    return this.http.get<Tournament[]>(this.api);
  }

  getById(id: number): Observable<Tournament> {
    return this.http.get<Tournament>(`${this.api}/${id}`);
  }

  getByStatus(status: TournamentStatus): Observable<Tournament[]> {
    return this.http.get<Tournament[]>(`${this.api}/status/${status}`);
  }

  create(request: TournamentRequest): Observable<Tournament> {
    return this.http.post<Tournament>(this.api, request);
  }

  update(id: number, request: TournamentRequest): Observable<Tournament> {
    return this.http.put<Tournament>(`${this.api}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${id}`);
  }

  updateStatus(id: number, status: TournamentStatus): Observable<Tournament> {
    return this.http.patch<Tournament>(
      `${this.api}/${id}/status?status=${status}`, {});
  }

  getMatches(id: number): Observable<Match[]> {
    return this.http.get<Match[]>(`${this.api}/${id}/matches`);
  }

  getMatchesByRound(id: number, round: number): Observable<Match[]> {
    return this.http.get<Match[]>(`${this.api}/${id}/matches/round/${round}`);
  }

  getRankings(id: number): Observable<Ranking[]> {
    return this.http.get<Ranking[]>(`${this.api}/${id}/rankings`);
  }

  getTeams(id: number): Observable<Team[]> {
    return this.http.get<Team[]>(`${this.api}/${id}/teams`);
  }

  generateMatches(id: number): Observable<Match[]> {
    return this.http.post<Match[]>(`${this.api}/${id}/generate-matches`, {});
  }

  generateNextRound(id: number): Observable<Match[]> {
    return this.http.post<Match[]>(`${this.api}/${id}/next-round`, {});
  }
}