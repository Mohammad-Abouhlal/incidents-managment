import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { formatMinutes, isoDate } from '../core/util';
import { TimeStore } from '../stores/time.store';
import { IconComponent } from '../ui/icon.component';
import { ModalComponent } from '../ui/modal.component';
import { PageHeaderComponent } from '../ui/page-header.component';

@Component({
  selector: 'app-time',
  imports: [FormsModule, DatePipe, IconComponent, ModalComponent, PageHeaderComponent],
  template: `
    <app-page-header title="Zeiterfassung" subtitle="Kommen und Gehen sowie Ihre Arbeitszeiten im Monat">
      <button type="button" class="btn" (click)="openManual()"><app-icon name="plus" /> Nachtrag erfassen</button>
    </app-page-header>

    <section class="card mb-6" aria-labelledby="today-h">
      <h2 id="today-h" class="card-title">Heute</h2>
      @switch (store.state()) {
        @case ('NOT_STARTED') {
          <button type="button" class="btn btn-success" (click)="store.clockIn(); refreshSoon()" [disabled]="store.busy()"><app-icon name="check" /> Kommen</button>
        }
        @case ('WORKING') {
          <div class="flex flex-wrap items-end gap-3">
            <p class="mr-4">Angemeldet seit <strong>{{ store.today()?.startTime?.slice(0, 5) }} Uhr</strong></p>
            <div class="field">
              <label class="label" for="brk">Pause (Minuten)</label>
              <input id="brk" class="input w-36" type="number" min="0" step="5" [(ngModel)]="breakMinutes" />
            </div>
            <button type="button" class="btn btn-danger" (click)="store.clockOut(breakMinutes, refresh)" [disabled]="store.busy()"><app-icon name="logout" /> Gehen</button>
          </div>
        }
        @case ('DONE') {
          <p>Heute abgeschlossen: {{ store.today()?.startTime?.slice(0, 5) }} – {{ store.today()?.endTime?.slice(0, 5) }} Uhr ({{ minutes(store.today()?.workedMinutes ?? 0) }}).</p>
        }
      }
    </section>

    <div class="mb-3 flex flex-wrap items-center justify-between gap-3">
      <div class="flex items-center gap-2" role="group" aria-label="Monat wählen">
        <button type="button" class="btn btn-sm" (click)="shift(-1)" aria-label="Vorheriger Monat">‹</button>
        <h2 class="min-w-40 text-center text-lg font-semibold" aria-live="polite">{{ monthLabel() }}</h2>
        <button type="button" class="btn btn-sm" (click)="shift(1)" aria-label="Nächster Monat">›</button>
      </div>
      <p class="font-semibold">Summe: {{ minutes(store.totalMinutes()) }}</p>
    </div>

    <div class="table-wrap">
      <table class="table">
        <caption class="sr-only">Zeiteinträge im gewählten Monat</caption>
        <thead>
          <tr><th scope="col">Datum</th><th scope="col">Kommen</th><th scope="col">Gehen</th><th scope="col">Pause</th><th scope="col">Gearbeitet</th><th scope="col">Status</th></tr>
        </thead>
        <tbody>
          @for (r of store.records(); track r.id) {
            <tr>
              <th scope="row" class="font-medium">{{ r.workDate | date: 'EEE, dd.MM.yyyy' }}</th>
              <td>{{ r.startTime.slice(0, 5) }}</td>
              <td>{{ r.endTime ? r.endTime.slice(0, 5) : 'läuft …' }}</td>
              <td>{{ r.breakMinutes }} min</td>
              <td>{{ minutes(r.workedMinutes) }}</td>
              <td><span class="badge bg-slate-100 text-slate-800">{{ statusLabel(r.status) }}</span></td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="py-8 text-center text-slate-600">Keine Einträge in diesem Monat.</td></tr>
          }
        </tbody>
      </table>
    </div>

    <app-modal heading="Zeiteintrag nachtragen" [isOpen]="manualOpen()" (closed)="manualOpen.set(false)">
      <form class="grid gap-4 sm:grid-cols-2" (ngSubmit)="saveManual()" ngNativeValidate>
        <div class="field sm:col-span-2"><label class="label" for="m-date">Datum</label><input id="m-date" class="input" type="date" name="d" [(ngModel)]="manual.workDate" required /></div>
        <div class="field"><label class="label" for="m-start">Kommen</label><input id="m-start" class="input" type="time" name="s" [(ngModel)]="manual.startTime" required /></div>
        <div class="field"><label class="label" for="m-end">Gehen</label><input id="m-end" class="input" type="time" name="e" [(ngModel)]="manual.endTime" required /></div>
        <div class="field"><label class="label" for="m-break">Pause (Minuten)</label><input id="m-break" class="input" type="number" min="0" name="b" [(ngModel)]="manual.breakMinutes" required /></div>
        <div class="flex justify-end gap-3 sm:col-span-2">
          <button type="button" class="btn" (click)="manualOpen.set(false)">Abbrechen</button>
          <button class="btn btn-primary">Speichern</button>
        </div>
      </form>
    </app-modal>
  `,
})
export class TimePage {
  protected readonly store = inject(TimeStore);
  protected breakMinutes = 30;
  protected readonly minutes = formatMinutes;
  protected readonly cursor = signal(startOfMonth(new Date()));
  protected readonly manualOpen = signal(false);
  protected manual = { workDate: isoDate(new Date()), startTime: '08:00', endTime: '16:30', breakMinutes: 30 };
  protected readonly monthLabel = computed(() => this.cursor().toLocaleDateString('de-DE', { month: 'long', year: 'numeric' }));

  protected readonly refresh = () => {
    this.store.loadToday();
    this.load();
  };

  constructor() {
    this.store.loadToday();
    this.load();
  }

  protected refreshSoon() {
    setTimeout(() => this.load(), 600);
  }

  protected shift(delta: number) {
    const c = this.cursor();
    this.cursor.set(new Date(c.getFullYear(), c.getMonth() + delta, 1));
    this.load();
  }

  protected openManual() {
    this.manualOpen.set(true);
  }

  protected saveManual() {
    this.store.createManual(this.manual, () => {
      this.manualOpen.set(false);
      this.refresh();
    });
  }

  protected statusLabel(s: string) {
    return ({ DRAFT: 'Entwurf', SUBMITTED: 'Eingereicht', APPROVED: 'Genehmigt', REJECTED: 'Abgelehnt' } as Record<string, string>)[s] ?? s;
  }

  private load() {
    const c = this.cursor();
    this.store.loadRange(isoDate(new Date(c.getFullYear(), c.getMonth(), 1)), isoDate(new Date(c.getFullYear(), c.getMonth() + 1, 0)));
  }
}

function startOfMonth(d: Date) {
  return new Date(d.getFullYear(), d.getMonth(), 1);
}

