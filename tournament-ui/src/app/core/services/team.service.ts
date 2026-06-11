import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  Team,
  TeamRequest,
  InviteRequest
} from '../../shared/models/team.model';

@Injectable({ providedIn: 'root' })
export class TeamService {
  private api = `${environment.apiUrl}/teams`;

  /** Emits whenever an invitation is accepted or declined from any component. */
  readonly invitationsChanged$ = new Subject<void>();

  constructor(private http: HttpClient) {}

  createTeam(tournamentId: number, request: TeamRequest): Observable<Team> {
    return this.http.post<Team>(
      `${this.api}?tournamentId=${tournamentId}`, request);
  }

  getTeamById(id: number): Observable<Team> {
    return this.http.get<Team>(`${this.api}/${id}`);
  }

  invitePlayer(teamId: number, request: InviteRequest): Observable<Team> {
    return this.http.post<Team>(`${this.api}/${teamId}/invite`, request);
  }

  acceptInvitation(teamId: number): Observable<Team> {
    return this.http.post<Team>(`${this.api}/${teamId}/accept`, {});
  }

  declineInvitation(teamId: number): Observable<void> {
    return this.http.post<void>(`${this.api}/${teamId}/decline`, {});
  }

  leaveTeam(teamId: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${teamId}/leave`);
  }

  disbandTeam(teamId: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${teamId}`);
  }
  kickMember(teamId: number, playerId: number): Observable<Team> {
  return this.http.delete<Team>(
    `${this.api}/${teamId}/members/${playerId}`);
  }

  setSubstitute(teamId: number, playerId: number): Observable<Team> {
    return this.http.patch<Team>(
      `${this.api}/${teamId}/members/${playerId}/substitute`, {});
  }

  promoteMember(teamId: number, playerId: number): Observable<Team> {
    return this.http.patch<Team>(
      `${this.api}/${teamId}/members/${playerId}/promote`, {});
  }

  getMyInvitations(): Observable<Team[]> {
    return this.http.get<Team[]>(`${this.api}/my-invitations`);
  }
  getMyTeams(): Observable<Team[]> {
  return this.http.get<Team[]>(`${this.api}/my-teams`);
}
}