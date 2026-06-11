import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AppNotification } from '../../shared/models/notification.model';

@Injectable({ providedIn: 'root' })
export class AppNotificationsService {
  private api = `${environment.apiUrl}/notifications`;

  constructor(private http: HttpClient) {}

  getUnread(): Observable<AppNotification[]> {
    return this.http.get<AppNotification[]>(this.api);
  }

  markAllRead(): Observable<void> {
    return this.http.patch<void>(`${this.api}/read-all`, {});
  }
}
