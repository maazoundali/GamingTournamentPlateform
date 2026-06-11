import { Injectable, PLATFORM_ID, Inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AuthResponse,
  LoginRequest,
  RegisterRequest
} from '../../shared/models/user.model';
import { jwtDecode } from 'jwt-decode';

interface JwtPayload {
  sub: string;
  userId: number;
  role: string;
  exp: number;
}

@Injectable({ providedIn: 'root' })
export class AuthService {

  private api            = `${environment.apiUrl}/auth`;
  private accessTokenKey = 'tournament_access_token';
  private refreshTokenKey= 'tournament_refresh_token';
  private isBrowser: boolean;

  private currentUserSubject =
    new BehaviorSubject<AuthResponse | null>(null);
  currentUser$ = this.currentUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {
    this.isBrowser = isPlatformBrowser(this.platformId);
    if (this.isBrowser) {
      this.currentUserSubject.next(this.loadUserFromStorage());
    }
  }

  // ── Login ──────────────────────────────────────────────

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.api}/login`, request)
      .pipe(tap(res => this.handleAuth(res)));
  }

  // ── Register ───────────────────────────────────────────

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.api}/register`, request)
      .pipe(tap(res => this.handleAuth(res)));
  }

  // ── Refresh access token ───────────────────────────────

  refreshAccessToken(): Observable<AuthResponse> {
    const refreshToken = this.getRefreshToken();
    return this.http.post<AuthResponse>(`${this.api}/refresh`, {
      refreshToken
    }).pipe(tap(res => this.handleAuth(res)));
  }

  // ── Logout ─────────────────────────────────────────────

  logout(): void {
    // Tell backend to revoke refresh token
    const token = this.getToken();
    if (token) {
      this.http.post(`${this.api}/logout`, {}).subscribe({
        error: () => {} // ignore errors on logout
      });
    }
    this.clearStorage();
    this.currentUserSubject.next(null);
    this.router.navigate(['/auth/login']);
  }

  // ── Token helpers ──────────────────────────────────────

  getToken(): string | null {
    if (!this.isBrowser) return null;
    return localStorage.getItem(this.accessTokenKey);
  }

  getRefreshToken(): string | null {
    if (!this.isBrowser) return null;
    return localStorage.getItem(this.refreshTokenKey);
  }

  isLoggedIn(): boolean {
    const token = this.getToken();
    if (!token) return false;
    try {
      const decoded = jwtDecode<JwtPayload>(token);
      return decoded.exp * 1000 > Date.now();
    } catch { return false; }
  }

  hasRefreshToken(): boolean {
    return !!this.getRefreshToken();
  }

  isAdmin(): boolean {
    return this.currentUserSubject.value?.role === 'ADMIN';
  }

  isPlayer(): boolean {
    return this.currentUserSubject.value?.role === 'PLAYER';
  }

  getCurrentUser(): AuthResponse | null {
    return this.currentUserSubject.value;
  }

  getCurrentUserId(): number | null {
    return this.currentUserSubject.value?.userId ?? null;
  }

  // ── Private ────────────────────────────────────────────

  private handleAuth(response: AuthResponse): void {
    if (this.isBrowser) {
      localStorage.setItem(this.accessTokenKey,  response.token);
      localStorage.setItem(this.refreshTokenKey, response.refreshToken);
    }
    this.currentUserSubject.next(response);
  }

  private clearStorage(): void {
    if (this.isBrowser) {
      localStorage.removeItem(this.accessTokenKey);
      localStorage.removeItem(this.refreshTokenKey);
    }
  }

  private loadUserFromStorage(): AuthResponse | null {
    if (!this.isBrowser) return null;

    const token = localStorage.getItem(this.accessTokenKey);
    const refreshToken = localStorage.getItem(this.refreshTokenKey);
    if (!token || !refreshToken) return null;

    try {
      const decoded = jwtDecode<JwtPayload>(token);
      // Even if access token is expired, we still load
      // the user — the interceptor will refresh it
      return {
        token,
        refreshToken,
        type: 'Bearer',
        userId: decoded.userId,
        username: decoded.sub,
        email: '',
        role: decoded.role as 'ADMIN' | 'PLAYER'
      };
    } catch { return null; }
  }
}