import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, finalize, map, shareReplay, tap } from 'rxjs';
import { API_URL } from './types';

interface AuthResponse {
  accessToken: string;
  refreshToken: string;
}

const ACCESS_KEY = 'incident.access';
const REFRESH_KEY = 'incident.refresh';

/** Signal-Store für Authentifizierung und Benutzerkontext. */
@Injectable({ providedIn: 'root' })
export class AuthStore {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly accessToken = signal<string | null>(sessionStorage.getItem(ACCESS_KEY));
  private readonly refreshToken = signal<string | null>(sessionStorage.getItem(REFRESH_KEY));
  private refreshing$: Observable<string> | null = null;

  readonly token = this.accessToken.asReadonly();
  readonly isLoggedIn = computed(() => !!this.accessToken());
  private readonly claims = computed<Record<string, any> | null>(() => decode(this.accessToken()));
  readonly username = computed<string>(() => this.claims()?.['sub'] ?? '');
  readonly departmentId = computed<number | null>(() => this.claims()?.['departmentId'] ?? null);
  readonly departmentName = computed<string>(() => this.claims()?.['departmentName'] ?? '');
  readonly displayName = computed<string>(() => this.claims()?.['displayName'] || this.claims()?.['sub'] || '');
  readonly initials = computed(() => this.displayName().split(' ').filter(Boolean).slice(0, 2).map((p: string) => p[0]?.toUpperCase()).join(''));
  readonly employeeId = computed<number | null>(() => this.claims()?.['employeeId'] ?? null);
  readonly isAdmin = computed(() => String(this.claims()?.['authorities'] ?? '').split(' ').includes('ROLE_ADMIN'));
  readonly isManager = computed(() => String(this.claims()?.['authorities'] ?? '').split(' ').includes('ROLE_MANAGER'));
  readonly roleLabel = computed(() => (this.isAdmin() ? 'Administrator' : this.isManager() ? 'Führungskraft' : 'Mitarbeiter/in'));

  login(usernameOrEmail: string, password: string) {
    return this.http.post<AuthResponse>(`${API_URL}/api/auth/login`, { usernameOrEmail, password }).pipe(tap((r) => this.store(r)));
  }

  /** Erneuert das Access-Token; parallele Aufrufe teilen sich eine Anfrage. */
  refresh(): Observable<string> {
    const refreshToken = this.refreshToken();
    if (!refreshToken) throw new Error('Kein Refresh-Token');
    if (!this.refreshing$) {
      this.refreshing$ = this.http.post<AuthResponse>(`${API_URL}/api/auth/refresh`, { refreshToken }).pipe(
        tap((r) => this.store(r)),
        map((r) => r.accessToken),
        finalize(() => (this.refreshing$ = null)),
        shareReplay(1),
      );
    }
    return this.refreshing$;
  }

  canRefresh() {
    return !!this.refreshToken();
  }

  logout() {
    const refreshToken = this.refreshToken();
    if (refreshToken) this.http.post(`${API_URL}/api/auth/logout`, { refreshToken }).subscribe({ error: () => {} });
    this.clear();
    this.router.navigate(['/login']);
  }

  expire() {
    this.clear();
    this.router.navigate(['/login']);
  }

  private store(r: AuthResponse) {
    sessionStorage.setItem(ACCESS_KEY, r.accessToken);
    sessionStorage.setItem(REFRESH_KEY, r.refreshToken);
    this.accessToken.set(r.accessToken);
    this.refreshToken.set(r.refreshToken);
  }

  private clear() {
    sessionStorage.removeItem(ACCESS_KEY);
    sessionStorage.removeItem(REFRESH_KEY);
    this.accessToken.set(null);
    this.refreshToken.set(null);
  }
}

function decode(token: string | null): Record<string, any> | null {
  if (!token) return null;
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(decodeURIComponent(escape(atob(payload))));
  } catch {
    return null;
  }
}

