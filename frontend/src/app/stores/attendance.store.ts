import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL, AttendanceRow, Holiday, PresenceStatus } from '../core/types';
import { ToastStore } from '../core/toast.store';
import { errorMessage } from '../core/util';

/** Signal-Store für Anwesenheit der Abteilung und Feiertage. */
@Injectable({ providedIn: 'root' })
export class AttendanceStore {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastStore);

  readonly rows = signal<AttendanceRow[]>([]);
  readonly holidays = signal<Holiday[]>([]);
  readonly loading = signal(false);

  readonly summary = computed(() => {
    const counts: Record<PresenceStatus, number> = { NOT_ARRIVED: 0, PRESENT: 0, LEFT: 0, VACATION: 0, SICK: 0, ABSENT: 0 };
    for (const r of this.rows()) counts[r.status]++;
    return counts;
  });

  load(date: string) {
    this.loading.set(true);
    this.http.get<AttendanceRow[]>(`${API_URL}/api/attendance`, { params: { date } }).subscribe({
      next: (rows) => {
        this.rows.set(rows);
        this.loading.set(false);
      },
      error: (e) => {
        this.loading.set(false);
        this.toast.error(errorMessage(e, 'Anwesenheit konnte nicht geladen werden.'));
      },
    });
  }

  loadHolidays(year: number, state: string) {
    this.http.get<Holiday[]>(`${API_URL}/api/holidays/${year}`, { params: { state } }).subscribe({
      next: (h) => this.holidays.set([...h].sort((a, b) => a.date.localeCompare(b.date))),
      error: (e) => this.toast.error(errorMessage(e, 'Feiertage konnten nicht geladen werden.')),
    });
  }
}

