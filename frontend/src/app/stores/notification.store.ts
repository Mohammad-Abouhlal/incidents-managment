import { Injectable, effect, inject, signal, untracked } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthStore } from '../core/auth.store';
import { API_URL, AppNotification } from '../core/types';

const POLL_INTERVAL_MS = 15000;

/** Signal-Store für Benachrichtigungen (leises Polling, keine Popups). */
@Injectable({ providedIn: 'root' })
export class NotificationStore {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthStore);
  private readonly base = `${API_URL}/api/notifications`;
  private timer: ReturnType<typeof setInterval> | null = null;

  readonly unreadCount = signal(0);
  readonly notifications = signal<AppNotification[]>([]);
  /** Zählt hoch, wenn neue Benachrichtigungen eintreffen, damit Listen sich aktualisieren. */
  readonly changeTick = signal(0);

  constructor() {
    effect(() => {
      const loggedIn = this.auth.isLoggedIn();
      untracked(() => (loggedIn ? this.start() : this.stop()));
    });
  }

  refresh() {
    this.http.get<number>(`${this.base}/unread-count`).subscribe({
      next: (count) => {
        if (count > this.unreadCount()) this.changeTick.update((v) => v + 1);
        this.unreadCount.set(count);
      },
      error: () => {},
    });
  }

  loadList() {
    this.http.get<AppNotification[]>(this.base).subscribe({ next: (l) => this.notifications.set(l), error: () => {} });
  }

  markRead(id: number) {
    return this.http.post<AppNotification>(`${this.base}/${id}/read`, {});
  }

  markAllRead() {
    return this.http.post<void>(`${this.base}/read-all`, {});
  }

  private start() {
    this.stop();
    this.refresh();
    this.timer = setInterval(() => this.refresh(), POLL_INTERVAL_MS);
  }

  private stop() {
    if (this.timer) clearInterval(this.timer);
    this.timer = null;
    this.unreadCount.set(0);
    this.notifications.set([]);
  }
}

