import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { PresenceStatus } from '../core/types';
import { formatMinutes, isoDate } from '../core/util';
import { AttendanceStore } from '../stores/attendance.store';
import { PageHeaderComponent } from '../ui/page-header.component';

const META: Record<PresenceStatus, { label: string; cls: string; symbol: string }> = {
  PRESENT: { label: 'Anwesend', cls: 'bg-emerald-100 text-emerald-950', symbol: '●' },
  LEFT: { label: 'Bereits gegangen', cls: 'bg-slate-200 text-slate-900', symbol: '○' },
  NOT_ARRIVED: { label: 'Noch nicht da', cls: 'bg-amber-100 text-amber-950', symbol: '◔' },
  VACATION: { label: 'Urlaub', cls: 'bg-sky-100 text-sky-950', symbol: '☀' },
  SICK: { label: 'Krank', cls: 'bg-rose-100 text-rose-950', symbol: '✚' },
  ABSENT: { label: 'Abwesend', cls: 'bg-rose-100 text-rose-950', symbol: '✕' },
};

@Component({
  selector: 'app-attendance',
  imports: [FormsModule, PageHeaderComponent],
  template: `
    <app-page-header title="Anwesenheit" subtitle="Wer ist heute in Ihrer Abteilung im Haus?">
      <div class="field">
        <label class="label" for="day">Datum</label>
        <input id="day" class="input" type="date" [ngModel]="date()" (ngModelChange)="change($event)" />
      </div>
    </app-page-header>

    <ul class="mb-6 flex flex-wrap gap-3" aria-label="Zusammenfassung">
      @for (s of order; track s) {
        @if (store.summary()[s] > 0) {
          <li class="badge text-sm" [class]="meta[s].cls"><span aria-hidden="true">{{ meta[s].symbol }}</span> {{ meta[s].label }}: {{ store.summary()[s] }}</li>
        }
      }
    </ul>

    <div class="table-wrap" [attr.aria-busy]="store.loading()">
      <table class="table">
        <caption class="sr-only">Anwesenheit der Abteilung am gewählten Tag</caption>
        <thead><tr><th scope="col">Mitarbeiter/in</th><th scope="col">Status</th><th scope="col">Kommen</th><th scope="col">Gehen</th><th scope="col">Gearbeitet</th></tr></thead>
        <tbody>
          @for (r of store.rows(); track r.employeeId) {
            <tr>
              <th scope="row" class="font-medium">{{ r.name }}</th>
              <td><span class="badge" [class]="meta[r.status].cls"><span aria-hidden="true">{{ meta[r.status].symbol }}</span> {{ meta[r.status].label }}</span></td>
              <td>{{ r.clockIn ? r.clockIn.slice(0, 5) : '–' }}</td>
              <td>{{ r.clockOut ? r.clockOut.slice(0, 5) : '–' }}</td>
              <td>{{ r.workedMinutes ? minutes(r.workedMinutes) : '–' }}</td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="py-8 text-center text-slate-600">Keine Daten.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class AttendancePage {
  protected readonly store = inject(AttendanceStore);
  protected readonly date = signal(isoDate(new Date()));
  protected readonly meta = META;
  protected readonly minutes = formatMinutes;
  protected readonly order: PresenceStatus[] = ['PRESENT', 'LEFT', 'NOT_ARRIVED', 'VACATION', 'SICK', 'ABSENT'];

  constructor() {
    this.store.load(this.date());
  }

  protected change(value: string) {
    if (!value) return;
    this.date.set(value);
    this.store.load(value);
  }
}

