import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL, LeaveRequest, VacationBalance } from '../core/types';
import { ToastStore } from '../core/toast.store';
import { errorMessage } from '../core/util';

/** Signal-Store für Urlaub: Kontingent, eigene Anträge, Genehmigungen. */
@Injectable({ providedIn: 'root' })
export class LeaveStore {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastStore);
  private readonly base = `${API_URL}/api/leave-requests`;

  readonly balance = signal<VacationBalance | null>(null);
  readonly mine = signal<LeaveRequest[]>([]);
  readonly pending = signal<LeaveRequest[]>([]);
  readonly team = signal<LeaveRequest[]>([]);
  readonly pendingCount = computed(() => this.pending().length);

  loadBalance(year: number) {
    this.http.get<VacationBalance>(`${API_URL}/api/vacation-balances/my`, { params: { year } }).subscribe({
      next: (b) => this.balance.set(b),
      error: () => this.balance.set(null),
    });
  }

  loadMine() {
    this.http.get<LeaveRequest[]>(`${this.base}/my`).subscribe({ next: (l) => this.mine.set(l), error: () => {} });
  }

  loadPending() {
    this.http.get<LeaveRequest[]>(`${this.base}/pending-approval`).subscribe({ next: (l) => this.pending.set(l), error: () => {} });
  }

  loadTeam() {
    this.http.get<LeaveRequest[]>(`${this.base}/team`).subscribe({ next: (l) => this.team.set(l), error: () => {} });
  }

  /** Der zweite Parameter bedeutet: angemeldeter Benutzer ist Führungskraft. */
  reloadAll(year: number, manager: boolean) {
    this.loadBalance(year);
    this.loadMine();
    if (manager) {
      this.loadPending();
      this.loadTeam();
    }
  }

  create(body: { startDate: string; endDate: string; comment: string }, year: number, admin: boolean, onDone?: () => void) {
    this.http.post<LeaveRequest>(this.base, body).subscribe({
      next: () => {
        this.toast.success('Urlaubsantrag wurde eingereicht.');
        this.reloadAll(year, admin);
        onDone?.();
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }

  cancel(id: number, year: number, admin: boolean) {
    this.act(this.http.put(`${this.base}/${id}/cancel`, {}), 'Antrag wurde storniert.', year, admin);
  }

  approve(id: number, year: number, admin: boolean) {
    this.act(this.http.put(`${this.base}/${id}/approve`, {}), 'Antrag wurde genehmigt.', year, admin);
  }

  reject(id: number, comment: string, year: number, admin: boolean) {
    this.act(this.http.put(`${this.base}/${id}/reject`, {}, { params: comment ? { comment } : {} }), 'Antrag wurde abgelehnt.', year, admin);
  }

  private act(request: import('rxjs').Observable<unknown>, success: string, year: number, admin: boolean) {
    request.subscribe({
      next: () => {
        this.toast.success(success);
        this.reloadAll(year, admin);
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }
}

