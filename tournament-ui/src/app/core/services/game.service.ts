import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Game, GameRequest } from '../../shared/models/game.model';

@Injectable({ providedIn: 'root' })
export class GameService {
  private api = `${environment.apiUrl}/games`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Game[]> {
    return this.http.get<Game[]>(this.api);
  }

  getById(id: number): Observable<Game> {
    return this.http.get<Game>(`${this.api}/${id}`);
  }

  search(keyword: string): Observable<Game[]> {
    return this.http.get<Game[]>(`${this.api}/search?keyword=${keyword}`);
  }

  create(request: GameRequest): Observable<Game> {
    return this.http.post<Game>(this.api, request);
  }

  update(id: number, request: GameRequest): Observable<Game> {
    return this.http.put<Game>(`${this.api}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${id}`);
  }
}