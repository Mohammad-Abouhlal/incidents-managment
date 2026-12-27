import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthStore } from '../core/auth.store';
import { LeaveRequest, LeaveStatus } from '../core/types';
import { isoDate } from '../core/util';
import { LeaveStore } from '../stores/leave.store';
import { IconComponent } from '../ui/icon.component';
import { ModalComponent } from '../ui/modal.component';
import { PageHeaderComponent } from '../ui/page-header.component';

const LABEL: Record<LeaveStatus, string> = {
  WAITING_FOR_APPROVAL: 'Wartet auf Genehmigung',
  APPROVED: 'Genehmigt',
  REJECTED: 'Abgelehnt',
  CANCELLED: 'Storniert',
};
const CLASS: Record<LeaveStatus, string> = {
  WAITING_FOR_APPROVAL: 'bg-amber-100 text-amber-950',
  APPROVED: 'bg-emerald-100 text-emerald-950',
  REJECTED: 'bg-red-100 text-red-950',
  CANCELLED: 'bg-slate-200 text-slate-800',
};

@Component({
  selector: 'app-leave',
  imports: [FormsModule, DatePipe, IconComponent, ModalComponent, PageHeaderComponent],
  template: `
    <app-page-header title="Urlaub" subtitle="Kontingent, Anträge und Genehmigungen">
      <button type="button" class="btn btn-primary" (click)="formOpen.set(true)"><app-icon name="plus" /> Urlaub beantragen</button>
    </app-page-header>

    <section class="card mb-6" aria-labelledby="bal-h">
      <h2 id="bal-h" class="card-title">Urlaubskonto {{ year }}</h2>
      @if (store.balance(); as b) {
        <div class="mb-3 h-3 overflow-hidden rounded-full bg-slate-200" role="progressbar" aria-label="Verbrauchter Urlaub"
             [attr.aria-valuenow]="b.usedDays + b.reservedDays" aria-valuemin="0" [attr.aria-valuemax]="total(b.annualEntitlement, b.carriedOverDays)">
          <div class="h-full bg-indigo-700" [style.width.%]="percent()"></div>
        </div>
        <dl class="grid grid-cols-2 gap-4 sm:grid-cols-5">
          <div><dt class="text-sm text-slate-600">Anspruch</dt><dd class="text-xl font-bold">{{ b.annualEntitlement }}</dd></div>
          <div><dt class="text-sm text-slate-600">Übertrag</dt><dd class="text-xl font-bold">{{ b.carriedOverDays }}</dd></div>
          <div><dt class="text-sm text-slate-600">Genommen</dt><dd class="text-xl font-bold">{{ b.usedDays }}</dd></div>
          <div><dt class="text-sm text-slate-600">Beantragt</dt><dd class="text-xl font-bold">{{ b.reservedDays }}</dd></div>
          <div><dt class="text-sm text-slate-600">Verfügbar</dt><dd class="text-xl font-bold text-indigo-800">{{ b.availableDays }}</dd></div>
        </dl>
      }
    </section>

    @if (store.pending().length) {
      <section class="mb-6" aria-labelledby="pend-h">
        <h2 id="pend-h" class="mb-3 text-lg font-semibold">Zur Genehmigung ({{ store.pending().length }})</h2>
        <div class="table-wrap">
          <table class="table">
            <caption class="sr-only">Urlaubsanträge Ihrer Mitarbeitenden</caption>
            <thead><tr><th scope="col">Mitarbeiter/in</th><th scope="col">Zeitraum</th><th scope="col">Tage</th><th scope="col">Kommentar</th><th scope="col">Aktionen</th></tr></thead>
            <tbody>
              @for (r of store.pending(); track r.id) {
                <tr>
                  <th scope="row">{{ r.employeeName }}</th>
                  <td>{{ r.startDate | date: 'dd.MM.yyyy' }} – {{ r.endDate | date: 'dd.MM.yyyy' }}</td>
                  <td>{{ r.leaveDays }}</td>
                  <td>{{ r.comment }}</td>
                  <td class="whitespace-nowrap">
                    <button type="button" class="btn btn-sm btn-success mr-2" (click)="store.approve(r.id, year, auth.isManager())" [attr.aria-label]="'Antrag von ' + r.employeeName + ' genehmigen'">Genehmigen</button>
                    <button type="button" class="btn btn-sm" (click)="askReject(r)" [attr.aria-label]="'Antrag von ' + r.employeeName + ' ablehnen'">Ablehnen</button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    }

    <section aria-labelledby="mine-h">
      <h2 id="mine-h" class="mb-3 text-lg font-semibold">Meine Anträge</h2>
      <div class="table-wrap">
        <table class="table">
          <caption class="sr-only">Meine Urlaubsanträge</caption>
          <thead><tr><th scope="col">Zeitraum</th><th scope="col">Tage</th><th scope="col">Status</th><th scope="col">Kommentar</th><th scope="col">Aktionen</th></tr></thead>
          <tbody>
            @for (r of store.mine(); track r.id) {
              <tr>
                <th scope="row" class="font-medium">{{ r.startDate | date: 'dd.MM.yyyy' }} – {{ r.endDate | date: 'dd.MM.yyyy' }}</th>
                <td>{{ r.leaveDays }}</td>
                <td><span class="badge" [class]="cls(r.status)">{{ label(r.status) }}</span></td>
                <td>{{ r.comment }}</td>
                <td>
                  @if (r.status === 'WAITING_FOR_APPROVAL') {
                    <button type="button" class="btn btn-sm" (click)="store.cancel(r.id, year, auth.isManager())">Stornieren</button>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="5" class="py-8 text-center text-slate-600">Noch keine Anträge.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </section>

    @if (auth.isManager()) {
      <section class="mt-8" aria-labelledby="dep-h">
        <h2 id="dep-h" class="mb-3 text-lg font-semibold">Urlaubsanträge meines Teams</h2>
        <div class="table-wrap">
          <table class="table">
            <caption class="sr-only">Urlaubsanträge meines Teams</caption>
            <thead><tr><th scope="col">Mitarbeiter/in</th><th scope="col">Zeitraum</th><th scope="col">Tage</th><th scope="col">Status</th></tr></thead>
            <tbody>
              @for (r of store.team(); track r.id) {
                <tr>
                  <th scope="row">{{ r.employeeName }}</th>
                  <td>{{ r.startDate | date: 'dd.MM.yyyy' }} – {{ r.endDate | date: 'dd.MM.yyyy' }}</td>
                  <td>{{ r.leaveDays }}</td>
                  <td><span class="badge" [class]="cls(r.status)">{{ label(r.status) }}</span></td>
                </tr>
              } @empty {
                <tr><td colspan="4" class="py-6 text-center text-slate-600">Keine Anträge.</td></tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    }

    <app-modal heading="Urlaub beantragen" [isOpen]="formOpen()" (closed)="formOpen.set(false)">
      <form class="grid gap-4 sm:grid-cols-2" (ngSubmit)="submit()" ngNativeValidate>
        <div class="field"><label class="label" for="l-start">Von</label><input id="l-start" class="input" type="date" name="s" [(ngModel)]="form.startDate" required /></div>
        <div class="field"><label class="label" for="l-end">Bis</label><input id="l-end" class="input" type="date" name="e" [(ngModel)]="form.endDate" [min]="form.startDate" required /></div>
        <div class="field sm:col-span-2"><label class="label" for="l-c">Kommentar (optional)</label><textarea id="l-c" class="input" rows="3" name="c" [(ngModel)]="form.comment"></textarea>
          <span class="hint">Wochenenden und Feiertage werden automatisch nicht als Urlaubstage gezählt.</span></div>
        <div class="flex justify-end gap-3 sm:col-span-2">
          <button type="button" class="btn" (click)="formOpen.set(false)">Abbrechen</button>
          <button class="btn btn-primary">Antrag senden</button>
        </div>
      </form>
    </app-modal>

    <app-modal heading="Antrag ablehnen" [isOpen]="!!rejecting()" (closed)="rejecting.set(null)">
      <form (ngSubmit)="confirmReject()" class="grid gap-4">
        <p>Antrag von <strong>{{ rejecting()?.employeeName }}</strong> ablehnen?</p>
        <div class="field"><label class="label" for="r-c">Begründung (optional)</label><textarea id="r-c" class="input" rows="3" name="rc" [(ngModel)]="rejectComment"></textarea></div>
        <div class="flex justify-end gap-3"><button type="button" class="btn" (click)="rejecting.set(null)">Abbrechen</button><button class="btn btn-danger">Ablehnen</button></div>
      </form>
    </app-modal>
  `,
})
export class LeavePage {
  protected readonly store = inject(LeaveStore);
  protected readonly auth = inject(AuthStore);
  protected readonly year = new Date().getFullYear();
  protected readonly formOpen = signal(false);
  protected readonly rejecting = signal<LeaveRequest | null>(null);
  protected rejectComment = '';
  protected form = { startDate: isoDate(new Date()), endDate: isoDate(new Date()), comment: '' };
  protected readonly percent = computed(() => {
    const b = this.store.balance();
    if (!b) return 0;
    const total = b.annualEntitlement + b.carriedOverDays;
    return total ? Math.min(100, ((b.usedDays + b.reservedDays) / total) * 100) : 0;
  });

  constructor() {
    this.store.reloadAll(this.year, this.auth.isManager());
  }

  protected label = (s: LeaveStatus) => LABEL[s];
  protected cls = (s: LeaveStatus) => CLASS[s];
  protected total = (a: number, b: number) => a + b;

  protected submit() {
    this.store.create(this.form, this.year, this.auth.isManager(), () => this.formOpen.set(false));
  }

  protected askReject(r: LeaveRequest) {
    this.rejectComment = '';
    this.rejecting.set(r);
  }

  protected confirmReject() {
    const r = this.rejecting();
    if (r) this.store.reject(r.id, this.rejectComment, this.year, this.auth.isManager());
    this.rejecting.set(null);
  }
}

