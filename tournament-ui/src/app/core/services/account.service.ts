import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  ChangePasswordRequest,
  ChangeEmailRequest,
  ResetPasswordRequest
} from '../../shared/models/user.model';

@Injectable({ providedIn: 'root' })
export class AccountService {

  private api = `${environment.apiUrl}/account`;

  constructor(private http: HttpClient) {}

  changePassword(request: ChangePasswordRequest):
      Observable<{ message: string }> {
    return this.http.put<{ message: string }>(
      `${this.api}/password`, request);
  }

  changeEmail(request: ChangeEmailRequest):
      Observable<{ message: string }> {
    return this.http.put<{ message: string }>(
      `${this.api}/email`, request);
  }

  resetPlayerPassword(playerId: number,
                       request: ResetPasswordRequest):
      Observable<{ message: string }> {
    return this.http.put<{ message: string }>(
      `${this.api}/players/${playerId}/reset-password`, request);
  }
}
