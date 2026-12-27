import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL, UserAccount } from '../core/types';
import { ToastStore } from '../core/toast.store';
import { errorMessage } from '../core/util';

/** Signal-Store für die Benutzerverwaltung (nur Admin, nur eigene Abteilung). */
@Injectable({ providedIn: 'root' })
export class AdminStore {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastStore);
  private readonly base = `${API_URL}/api/admin/users`;

  readonly users = signal<UserAccount[]>([]);
  readonly managers = computed(() => this.users().filter((u) => u.manager && u.enabled));
  readonly loading = signal(false);

  load() {
    this.loading.set(true);
    this.http.get<UserAccount[]>(this.base).subscribe({
      next: (u) => {
        this.users.set(u);
        this.loading.set(false);
      },
      error: (e) => {
        this.loading.set(false);
        this.toast.error(errorMessage(e, 'Benutzer konnten nicht geladen werden.'));
      },
    });
  }

  create(body: { username: string; email: string; password: string; firstName: string; lastName: string; admin: boolean; manager: boolean; managerId: number | null }, onDone?: () => void) {
    this.http.post<UserAccount>(this.base, body).subscribe({
      next: (u) => {
        this.toast.success(`Benutzer „${u.username}“ wurde angelegt.`);
        this.load();
        onDone?.();
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }

  update(id: number, body: Partial<{ firstName: string; lastName: string; email: string; admin: boolean; manager: boolean; managerId: number | null; enabled: boolean }>, message: string, onDone?: () => void) {
    this.http.put<UserAccount>(`${this.base}/${id}`, body).subscribe({
      next: () => {
        this.toast.success(message);
        this.load();
        onDone?.();
      },
      error: (e) => {
        this.toast.error(errorMessage(e));
        this.load();
      },
    });
  }

  resetPassword(id: number, password: string, onDone?: () => void) {
    this.http.post<void>(`${this.base}/${id}/reset-password`, { password }).subscribe({
      next: () => {
        this.toast.success('Passwort wurde zurückgesetzt.');
        onDone?.();
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }
}

