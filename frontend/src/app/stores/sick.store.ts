import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL, SickLeave } from '../core/types';
import { ToastStore } from '../core/toast.store';
import { errorMessage } from '../core/util';

/** Signal-Store für Krankmeldungen. */
@Injectable({ providedIn: 'root' })
export class SickStore {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastStore);
  private readonly base = `${API_URL}/api/sick-leaves`;

  readonly mine = signal<SickLeave[]>([]);
  readonly team = signal<SickLeave[]>([]);

  load(manager: boolean) {
    this.http.get<SickLeave[]>(`${this.base}/my`).subscribe({ next: (l) => this.mine.set(l), error: () => {} });
    if (manager) this.http.get<SickLeave[]>(`${this.base}/team`).subscribe({ next: (l) => this.team.set(l), error: () => {} });
  }

  report(body: { startDate: string; endDate: string }, admin: boolean, onDone?: () => void) {
    this.http.post<SickLeave>(this.base, body).subscribe({
      next: () => {
        this.toast.success('Krankmeldung wurde erfasst. Gute Besserung!');
        this.load(admin);
        onDone?.();
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }

  cancel(id: number, admin: boolean) {
    this.http.put(`${this.base}/${id}/cancel`, {}).subscribe({
      next: () => {
        this.toast.success('Krankmeldung wurde storniert.');
        this.load(admin);
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }

  confirm(id: number, certificateRequired: boolean) {
    this.http.put(`${this.base}/${id}/confirm`, {}, { params: { certificateRequired } }).subscribe({
      next: () => {
        this.toast.success('Krankmeldung wurde bestätigt.');
        this.load(true);
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }
}

