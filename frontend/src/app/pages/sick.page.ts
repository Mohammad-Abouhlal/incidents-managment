import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthStore } from '../core/auth.store';
import { SickLeave, SickStatus } from '../core/types';
import { isoDate } from '../core/util';
import { SickStore } from '../stores/sick.store';
import { IconComponent } from '../ui/icon.component';
import { ModalComponent } from '../ui/modal.component';
import { PageHeaderComponent } from '../ui/page-header.component';

const LABEL: Record<SickStatus, string> = { REPORTED: 'Gemeldet', CONFIRMED: 'Bestätigt', CANCELLED: 'Storniert' };
const CLASS: Record<SickStatus, string> = {
  REPORTED: 'bg-amber-100 text-amber-950',
  CONFIRMED: 'bg-emerald-100 text-emerald-950',
  CANCELLED: 'bg-slate-200 text-slate-800',
};

@Component({
  selector: 'app-sick',
  imports: [FormsModule, DatePipe, IconComponent, ModalComponent, PageHeaderComponent],
  template: `
    <app-page-header title="Krankmeldung" subtitle="Krankheit melden und verwalten">
      <button type="button" class="btn btn-primary" (click)="formOpen.set(true)"><app-icon name="plus" /> Krank melden</button>
    </app-page-header>

    <section aria-labelledby="mine-h">
      <h2 id="mine-h" class="mb-3 text-lg font-semibold">Meine Krankmeldungen</h2>
      <div class="table-wrap">
        <table class="table">
          <caption class="sr-only">Meine Krankmeldungen</caption>
          <thead><tr><th scope="col">Zeitraum</th><th scope="col">Status</th><th scope="col">Attest</th><th scope="col">Aktionen</th></tr></thead>
          <tbody>
            @for (s of store.mine(); track s.id) {
              <tr>
                <th scope="row" class="font-medium">{{ s.startDate | date: 'dd.MM.yyyy' }} – {{ s.endDate | date: 'dd.MM.yyyy' }}</th>
                <td><span class="badge" [class]="cls(s.status)">{{ label(s.status) }}</span></td>
                <td>{{ s.certificateRequired ? 'erforderlich' : '–' }}</td>
                <td>@if (s.status !== 'CANCELLED') { <button type="button" class="btn btn-sm" (click)="store.cancel(s.id, auth.isManager())">Stornieren</button> }</td>
              </tr>
            } @empty {
              <tr><td colspan="4" class="py-8 text-center text-slate-600">Keine Krankmeldungen.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </section>

    @if (auth.isManager()) {
      <section class="mt-8" aria-labelledby="dep-h">
        <h2 id="dep-h" class="mb-3 text-lg font-semibold">Krankmeldungen meines Teams</h2>
        <div class="table-wrap">
          <table class="table">
            <caption class="sr-only">Krankmeldungen meines Teams</caption>
            <thead><tr><th scope="col">Mitarbeiter/in</th><th scope="col">Zeitraum</th><th scope="col">Status</th><th scope="col">Aktionen</th></tr></thead>
            <tbody>
              @for (s of store.team(); track s.id) {
                <tr>
                  <th scope="row">{{ s.employeeName }}</th>
                  <td>{{ s.startDate | date: 'dd.MM.yyyy' }} – {{ s.endDate | date: 'dd.MM.yyyy' }}</td>
                  <td><span class="badge" [class]="cls(s.status)">{{ label(s.status) }}</span></td>
                  <td class="whitespace-nowrap">
                    @if (s.status === 'REPORTED') {
                      <button type="button" class="btn btn-sm btn-success mr-2" (click)="askConfirm(s)" [attr.aria-label]="'Krankmeldung von ' + s.employeeName + ' bestätigen'">Bestätigen</button>
                    }
                    @if (s.status !== 'CANCELLED') {
                      <button type="button" class="btn btn-sm" (click)="store.cancel(s.id, true)" [attr.aria-label]="'Krankmeldung von ' + s.employeeName + ' stornieren'">Stornieren</button>
                    }
                  </td>
                </tr>
              } @empty {
                <tr><td colspan="4" class="py-6 text-center text-slate-600">Keine Krankmeldungen.</td></tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    }

    <app-modal heading="Krank melden" [isOpen]="formOpen()" (closed)="formOpen.set(false)">
      <form class="grid gap-4 sm:grid-cols-2" (ngSubmit)="submit()" ngNativeValidate>
        <div class="field"><label class="label" for="s-start">Erster Krankheitstag</label><input id="s-start" class="input" type="date" name="s" [(ngModel)]="form.startDate" required /></div>
        <div class="field"><label class="label" for="s-end">Voraussichtlich bis</label><input id="s-end" class="input" type="date" name="e" [(ngModel)]="form.endDate" [min]="form.startDate" required /></div>
        <div class="flex justify-end gap-3 sm:col-span-2">
          <button type="button" class="btn" (click)="formOpen.set(false)">Abbrechen</button>
          <button class="btn btn-primary">Melden</button>
        </div>
      </form>
    </app-modal>

    <app-modal heading="Krankmeldung bestätigen" [isOpen]="!!confirming()" (closed)="confirming.set(null)">
      <form class="grid gap-4" (ngSubmit)="confirm()">
        <p>Krankmeldung von <strong>{{ confirming()?.employeeName }}</strong> bestätigen.</p>
        <label class="flex items-center gap-3"><input type="checkbox" class="size-5" name="cert" [(ngModel)]="certificate" /> Ärztliches Attest erforderlich</label>
        <div class="flex justify-end gap-3"><button type="button" class="btn" (click)="confirming.set(null)">Abbrechen</button><button class="btn btn-success">Bestätigen</button></div>
      </form>
    </app-modal>
  `,
})
export class SickPage {
  protected readonly store = inject(SickStore);
  protected readonly auth = inject(AuthStore);
  protected readonly formOpen = signal(false);
  protected readonly confirming = signal<SickLeave | null>(null);
  protected certificate = false;
  protected form = { startDate: isoDate(new Date()), endDate: isoDate(new Date()) };

  constructor() {
    this.store.load(this.auth.isManager());
  }

  protected label = (s: SickStatus) => LABEL[s];
  protected cls = (s: SickStatus) => CLASS[s];

  protected submit() {
    this.store.report(this.form, this.auth.isManager(), () => this.formOpen.set(false));
  }

  protected askConfirm(s: SickLeave) {
    this.certificate = false;
    this.confirming.set(s);
  }

  protected confirm() {
    const s = this.confirming();
    if (s) this.store.confirm(s.id, this.certificate);
    this.confirming.set(null);
  }
}

