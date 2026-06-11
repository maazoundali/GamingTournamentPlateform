import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Match, MatchResultRequest } from '../../shared/models/match.model';

@Injectable({ providedIn: 'root' })
export class MatchService {
  private api = `${environment.apiUrl}/matches`;

  constructor(private http: HttpClient) {}

  getById(id: number): Observable<Match> {
    return this.http.get<Match>(`${this.api}/${id}`);
  }

  getPlayerMatches(playerId: number): Observable<Match[]> {
    return this.http.get<Match[]>(`${this.api}/player/${playerId}`);
  }

  submitResult(id: number, request: MatchResultRequest): Observable<Match> {
    return this.http.put<Match>(`${this.api}/${id}/result`, request);
  }
}