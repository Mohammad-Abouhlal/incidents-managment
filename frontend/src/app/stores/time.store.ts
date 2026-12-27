import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL, TimeRecord } from '../core/types';
import { ToastStore } from '../core/toast.store';
import { errorMessage } from '../core/util';

/** Signal-Store für Kommen/Gehen und Zeiteinträge. */
@Injectable({ providedIn: 'root' })
export class TimeStore {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastStore);
  private readonly base = `${API_URL}/api/time-records`;

  readonly today = signal<TimeRecord | null>(null);
  readonly records = signal<TimeRecord[]>([]);
  readonly busy = signal(false);

  /** NOT_STARTED = noch nicht gekommen, WORKING = anwesend, DONE = bereits gegangen */
  readonly state = computed<'NOT_STARTED' | 'WORKING' | 'DONE'>(() => {
    const t = this.today();
    return !t ? 'NOT_STARTED' : t.endTime ? 'DONE' : 'WORKING';
  });
  readonly totalMinutes = computed(() => this.records().reduce((sum, r) => sum + r.workedMinutes, 0));

  loadToday() {
    this.http.get<TimeRecord>(`${this.base}/today`, { observe: 'response' }).subscribe({
      next: (r) => this.today.set(r.status === 204 ? null : r.body),
      error: () => this.today.set(null),
    });
  }

  loadRange(from: string, to: string) {
    this.http.get<TimeRecord[]>(this.base, { params: { from, to } }).subscribe({
      next: (list) => this.records.set(list),
      error: (e) => this.toast.error(errorMessage(e, 'Zeiteinträge konnten nicht geladen werden.')),
    });
  }

  clockIn() {
    this.busy.set(true);
    this.http.post<TimeRecord>(`${this.base}/clock-in`, {}).subscribe({
      next: (r) => {
        this.today.set(r);
        this.busy.set(false);
        this.toast.success(`Kommen um ${r.startTime.slice(0, 5)} Uhr erfasst.`);
      },
      error: (e) => this.fail(e),
    });
  }

  clockOut(breakMinutes: number, onDone?: () => void) {
    this.busy.set(true);
    this.http.post<TimeRecord>(`${this.base}/clock-out`, { breakMinutes }).subscribe({
      next: (r) => {
        this.today.set(r);
        this.busy.set(false);
        this.toast.success(`Gehen um ${r.endTime?.slice(0, 5)} Uhr erfasst.`);
        onDone?.();
      },
      error: (e) => this.fail(e),
    });
  }

  createManual(body: { workDate: string; startTime: string; endTime: string; breakMinutes: number }, onDone?: () => void) {
    this.http.post<TimeRecord>(this.base, body).subscribe({
      next: () => {
        this.toast.success('Zeiteintrag gespeichert.');
        onDone?.();
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }

  private fail(e: unknown) {
    this.busy.set(false);
    this.toast.error(errorMessage(e));
    this.loadToday();
  }
}

