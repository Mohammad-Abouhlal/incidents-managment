import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthStore } from '../core/auth.store';
import { formatMinutes, isoDate } from '../core/util';
import { AttendanceStore } from '../stores/attendance.store';
import { IncidentStore } from '../stores/incident.store';
import { LeaveStore } from '../stores/leave.store';
import { TimeStore } from '../stores/time.store';
import { IconComponent } from '../ui/icon.component';
import { PageHeaderComponent } from '../ui/page-header.component';

@Component({
  selector: 'app-dashboard',
  imports: [FormsModule, RouterLink, IconComponent, PageHeaderComponent],
  template: `
    <app-page-header [title]="'Guten Tag, ' + auth.username()" subtitle="Ihr Arbeitstag auf einen Blick" />

    <div class="grid gap-6 lg:grid-cols-3">
      <!-- Kommen / Gehen -->
      <section class="card lg:col-span-2" aria-labelledby="clock-h">
        <h2 id="clock-h" class="card-title">Kommen / Gehen</h2>
        @switch (time.state()) {
          @case ('NOT_STARTED') {
            <p class="mb-4 text-slate-700">Sie sind heute noch nicht angemeldet.</p>
            <button type="button" class="btn btn-success" (click)="time.clockIn()" [disabled]="time.busy()"><app-icon name="check" /> Kommen</button>
          }
          @case ('WORKING') {
            <p class="mb-4 text-slate-700">Angemeldet seit <strong>{{ time.today()?.startTime?.slice(0, 5) }} Uhr</strong>.</p>
            <div class="flex flex-wrap items-end gap-3">
              <div class="field">
                <label class="label" for="break">Pause (Minuten)</label>
                <input id="break" class="input w-36" type="number" min="0" step="5" [(ngModel)]="breakMinutes" />
              </div>
              <button type="button" class="btn btn-danger" (click)="time.clockOut(breakMinutes, reloadToday)" [disabled]="time.busy()"><app-icon name="logout" /> Gehen</button>
            </div>
          }
          @case ('DONE') {
            <p class="text-slate-700">
              Heute: <strong>{{ time.today()?.startTime?.slice(0, 5) }}</strong> – <strong>{{ time.today()?.endTime?.slice(0, 5) }} Uhr</strong>,
              gearbeitet <strong>{{ minutes(time.today()?.workedMinutes ?? 0) }}</strong>. Schönen Feierabend!
            </p>
          }
        }
      </section>

      <!-- Urlaub -->
      <section class="card" aria-labelledby="vac-h">
        <h2 id="vac-h" class="card-title">Resturlaub {{ year }}</h2>
        @if (leave.balance(); as b) {
          <p class="text-4xl font-bold text-indigo-800">{{ b.availableDays }} <span class="text-base font-medium text-slate-600">Tage</span></p>
          <p class="mt-1 text-sm text-slate-600">{{ b.usedDays }} genommen · {{ b.reservedDays }} beantragt</p>
        } @else {
          <p class="text-slate-600">Wird geladen …</p>
        }
        <a routerLink="/leave" class="mt-4 inline-block font-semibold text-indigo-800 underline">Urlaub beantragen</a>
      </section>

      <!-- Abteilung heute -->
      <section class="card lg:col-span-2" aria-labelledby="att-h">
        <h2 id="att-h" class="card-title">Abteilung heute</h2>
        <dl class="grid grid-cols-2 gap-4 sm:grid-cols-4">
          <div><dt class="text-sm text-slate-600">Anwesend</dt><dd class="text-2xl font-bold text-emerald-800">{{ attendance.summary().PRESENT }}</dd></div>
          <div><dt class="text-sm text-slate-600">Im Urlaub</dt><dd class="text-2xl font-bold text-sky-800">{{ attendance.summary().VACATION }}</dd></div>
          <div><dt class="text-sm text-slate-600">Abwesend/Krank</dt><dd class="text-2xl font-bold text-amber-800">{{ attendance.summary().SICK + attendance.summary().ABSENT }}</dd></div>
          <div><dt class="text-sm text-slate-600">Noch nicht da</dt><dd class="text-2xl font-bold text-slate-800">{{ attendance.summary().NOT_ARRIVED }}</dd></div>
        </dl>
        <a routerLink="/attendance" class="mt-4 inline-block font-semibold text-indigo-800 underline">Details zur Anwesenheit</a>
      </section>

      <section class="card" aria-labelledby="todo-h">
        <h2 id="todo-h" class="card-title">Offene Aufgaben</h2>
        <ul class="space-y-3">
          <li>
            <a routerLink="/incidents" class="flex items-center justify-between font-semibold text-indigo-800 underline">
              <span>Offene Incidents</span><span class="badge bg-indigo-100 text-indigo-900">{{ incidents.openCount() }}</span>
            </a>
          </li>
          <li>
            <a routerLink="/leave" class="flex items-center justify-between font-semibold text-indigo-800 underline">
              <span>Urlaubsanträge zur Genehmigung</span><span class="badge bg-amber-100 text-amber-900">{{ leave.pendingCount() }}</span>
            </a>
          </li>
        </ul>
      </section>
    </div>
  `,
})
export class DashboardPage {
  protected readonly auth = inject(AuthStore);
  protected readonly time = inject(TimeStore);
  protected readonly leave = inject(LeaveStore);
  protected readonly attendance = inject(AttendanceStore);
  protected readonly incidents = inject(IncidentStore);
  protected readonly year = new Date().getFullYear();
  protected breakMinutes = 30;
  protected readonly minutes = formatMinutes;
  protected readonly reloadToday = () => this.time.loadToday();

  constructor() {
    this.time.loadToday();
    this.leave.loadBalance(this.year);
    if (this.auth.isManager()) this.leave.loadPending();
    this.attendance.load(isoDate(new Date()));
    this.incidents.load();
  }
}

