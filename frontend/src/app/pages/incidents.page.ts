import { DatePipe } from '@angular/common';
import { Component, effect, inject, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { AuthStore } from '../core/auth.store';
import { Incident, IncidentRequest, IncidentStatus } from '../core/types';
import { isoDate } from '../core/util';
import { IncidentStore } from '../stores/incident.store';
import { NotificationStore } from '../stores/notification.store';
import { IconComponent } from '../ui/icon.component';
import { ModalComponent } from '../ui/modal.component';
import { PageHeaderComponent } from '../ui/page-header.component';

const STATUS: Record<IncidentStatus, { label: string; cls: string; symbol: string }> = {
  OPEN: { label: 'Offen', cls: 'bg-amber-100 text-amber-950', symbol: '◔' },
  IN_PROGRESS: { label: 'In Bearbeitung', cls: 'bg-sky-100 text-sky-950', symbol: '▶' },
  COMPLETED: { label: 'Abgeschlossen', cls: 'bg-emerald-100 text-emerald-950', symbol: '✔' },
  CANCELLED: { label: 'Storniert', cls: 'bg-slate-200 text-slate-900', symbol: '✕' },
};

const emptyForm = (): IncidentRequest => ({
  insuranceCompany: '', insuranceNumber: '', claimNumber: '', accidentDate: isoDate(new Date()),
  accidentLocation: '', damagedDescription: '', vehicleRegistration: '', vehicleManufacturer: '',
  vehicleModel: '', description: '', assignedToId: null,
});

@Component({
  selector: 'app-incidents',
  imports: [FormsModule, DatePipe, IconComponent, ModalComponent, PageHeaderComponent],
  template: `
    <app-page-header title="Incidents" [subtitle]="'Schadensfälle der Abteilung ' + (auth.departmentId() ?? '')">
      <button type="button" class="btn btn-primary" (click)="openCreate()"><app-icon name="plus" /> Neuer Incident</button>
    </app-page-header>

    <!-- Suche und Filter -->
    <form class="card mb-4 grid gap-4 sm:grid-cols-3" role="search" aria-label="Incidents durchsuchen" (submit)="$event.preventDefault()">
      <div class="field sm:col-span-1">
        <label class="label" for="q">Suche</label>
        <input id="q" class="input" type="search" placeholder="Versicherung, Ort, Kennzeichen, Nr. …" [ngModel]="store.search()" (ngModelChange)="store.search.set($event)" name="q" />
      </div>
      <div class="field">
        <label class="label" for="st">Status</label>
        <select id="st" class="input" [ngModel]="store.statusFilter()" (ngModelChange)="store.statusFilter.set($event)" name="st">
          <option value="">Alle</option>
          @for (s of statuses; track s) { <option [value]="s">{{ meta[s].label }}</option> }
        </select>
      </div>
      <div class="field">
        <label class="label" for="as">Bearbeiter</label>
        <select id="as" class="input" [ngModel]="store.assigneeFilter()" (ngModelChange)="store.assigneeFilter.set($event)" name="as">
          <option value="">Alle</option>
          <option value="NONE">Nicht zugewiesen</option>
          @for (c of store.colleagues(); track c.id) { <option [ngValue]="c.id">{{ c.name }}</option> }
        </select>
      </div>
    </form>
    <p class="mb-2 text-sm text-slate-700" aria-live="polite">{{ store.filtered().length }} von {{ store.incidents().length }} Incidents</p>

    <div class="table-wrap" [attr.aria-busy]="store.loading()">
      <table class="table">
        <caption class="sr-only">Incidents der Abteilung</caption>
        <thead>
          <tr>
            <th scope="col">Nr.</th><th scope="col">Status</th><th scope="col">Versicherung</th><th scope="col">Unfallort / Datum</th>
            <th scope="col">Schaden &amp; KFZ</th><th scope="col">Bearbeiter</th><th scope="col">Aktionen</th>
          </tr>
        </thead>
        <tbody>
          @for (i of store.filtered(); track i.id) {
            <tr [id]="'incident-' + i.id" tabindex="-1" [class.bg-yellow-100]="highlightId() === i.id" [attr.aria-current]="highlightId() === i.id ? 'true' : null">
              <th scope="row" class="font-semibold">#{{ i.id }}</th>
              <td><span class="badge" [class]="meta[i.status].cls"><span aria-hidden="true">{{ meta[i.status].symbol }}</span> {{ meta[i.status].label }}</span></td>
              <td>
                <div class="font-medium">{{ i.insuranceCompany }}</div>
                <div class="text-xs text-slate-600">{{ i.insuranceNumber }} {{ i.claimNumber ? '· Schaden ' + i.claimNumber : '' }}</div>
              </td>
              <td>
                <div>{{ i.accidentLocation }}</div>
                <div class="text-xs text-slate-600">{{ i.accidentDate | date: 'dd.MM.yyyy' }}</div>
              </td>
              <td>
                <div>{{ i.damagedDescription }}</div>
                <div class="text-xs text-slate-600">{{ i.vehicleRegistration }} {{ i.vehicleManufacturer }} {{ i.vehicleModel }}</div>
              </td>
              <td>
                @if (editable(i)) {
                  <label class="sr-only" [for]="'as-' + i.id">Bearbeiter für Incident {{ i.id }}</label>
                  <select [id]="'as-' + i.id" class="input min-h-9 py-1" [ngModel]="i.assignedToId" (ngModelChange)="store.assign(i.id, $event)" [name]="'as' + i.id">
                    <option [ngValue]="null" disabled>– zuweisen –</option>
                    @for (c of store.colleagues(); track c.id) { <option [ngValue]="c.id">{{ c.name }}</option> }
                  </select>
                } @else {
                  {{ store.colleagueName(i.assignedToId) || '–' }}
                }
              </td>
              <td class="whitespace-nowrap">
                <button type="button" class="btn btn-sm mr-1" (click)="openEdit(i)" [attr.aria-label]="(editable(i) ? 'Incident ' + i.id + ' bearbeiten' : 'Details zu Incident ' + i.id)">
                  <app-icon name="edit" [size]="16" /> {{ editable(i) ? 'Bearbeiten' : 'Details' }}
                </button>
                @if (editable(i)) {
                  <button type="button" class="btn btn-sm btn-success mr-1" (click)="ask('complete', i)" [attr.aria-label]="'Incident ' + i.id + ' abschließen'"><app-icon name="check" [size]="16" /> Abschließen</button>
                  <button type="button" class="btn btn-sm" (click)="ask('cancel', i)" [attr.aria-label]="'Incident ' + i.id + ' stornieren'">Stornieren</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7" class="py-10 text-center text-slate-600">Keine Incidents gefunden.</td></tr>
          }
        </tbody>
      </table>
    </div>

    <!-- Anlegen / Bearbeiten -->
    <app-modal [heading]="dialogTitle()" [isOpen]="formOpen()" (closed)="formOpen.set(false)">
      <form class="grid gap-4 sm:grid-cols-2" (ngSubmit)="save()" ngNativeValidate>
        <fieldset class="contents" [disabled]="readOnly()">
          <div class="field"><label class="label" for="f-ins">Versicherung *</label><input id="f-ins" class="input" name="ins" [(ngModel)]="form.insuranceCompany" required /></div>
          <div class="field"><label class="label" for="f-insno">Versicherungsnummer</label><input id="f-insno" class="input" name="insno" [(ngModel)]="form.insuranceNumber" /></div>
          <div class="field"><label class="label" for="f-claim">Schadensnummer</label><input id="f-claim" class="input" name="claim" [(ngModel)]="form.claimNumber" /></div>
          <div class="field"><label class="label" for="f-date">Unfalldatum *</label><input id="f-date" class="input" type="date" name="date" [(ngModel)]="form.accidentDate" required /></div>
          <div class="field sm:col-span-2"><label class="label" for="f-loc">Unfallort *</label><input id="f-loc" class="input" name="loc" [(ngModel)]="form.accidentLocation" required /></div>
          <div class="field sm:col-span-2"><label class="label" for="f-dmg">Was wurde beschädigt? *</label><input id="f-dmg" class="input" name="dmg" [(ngModel)]="form.damagedDescription" required /></div>
          <div class="field"><label class="label" for="f-reg">KFZ-Kennzeichen</label><input id="f-reg" class="input" name="reg" [(ngModel)]="form.vehicleRegistration" /></div>
          <div class="field"><label class="label" for="f-man">Hersteller</label><input id="f-man" class="input" name="man" [(ngModel)]="form.vehicleManufacturer" /></div>
          <div class="field"><label class="label" for="f-mod">Modell</label><input id="f-mod" class="input" name="mod" [(ngModel)]="form.vehicleModel" /></div>
          <div class="field">
            <label class="label" for="f-as">Bearbeiter</label>
            <select id="f-as" class="input" name="as" [(ngModel)]="form.assignedToId">
              <option [ngValue]="null">– nicht zugewiesen –</option>
              @for (c of store.colleagues(); track c.id) { <option [ngValue]="c.id">{{ c.name }}</option> }
            </select>
          </div>
          <div class="field sm:col-span-2"><label class="label" for="f-desc">Beschreibung</label><textarea id="f-desc" class="input" rows="3" name="desc" [(ngModel)]="form.description"></textarea></div>
        </fieldset>
        <p class="hint sm:col-span-2">Pflichtfelder sind mit * gekennzeichnet.</p>
        <div class="flex justify-end gap-3 sm:col-span-2">
          <button type="button" class="btn" (click)="formOpen.set(false)">{{ readOnly() ? 'Schließen' : 'Abbrechen' }}</button>
          @if (!readOnly()) { <button class="btn btn-primary">Speichern</button> }
        </div>
      </form>
    </app-modal>

    <!-- Bestätigung -->
    <app-modal [heading]="confirm()?.action === 'complete' ? 'Incident abschließen?' : 'Incident stornieren?'" [isOpen]="!!confirm()" (closed)="confirm.set(null)">
      <p class="mb-5">
        @if (confirm()?.action === 'complete') {
          Incident <strong>#{{ confirm()?.incident?.id }}</strong> wird abgeschlossen. Alle Mitarbeitenden Ihrer Abteilung werden benachrichtigt.
        } @else {
          Incident <strong>#{{ confirm()?.incident?.id }}</strong> wird storniert. Das kann nicht rückgängig gemacht werden.
        }
      </p>
      <div class="flex justify-end gap-3">
        <button type="button" class="btn" (click)="confirm.set(null)">Abbrechen</button>
        <button type="button" class="btn" [class]="confirm()?.action === 'complete' ? 'btn-success' : 'btn-danger'" (click)="doConfirm()">
          {{ confirm()?.action === 'complete' ? 'Abschließen' : 'Stornieren' }}
        </button>
      </div>
    </app-modal>
  `,
})
export class IncidentsPage {
  protected readonly auth = inject(AuthStore);
  protected readonly store = inject(IncidentStore);
  private readonly notifications = inject(NotificationStore);
  private readonly route = inject(ActivatedRoute);

  protected readonly meta = STATUS;
  protected readonly statuses: IncidentStatus[] = ['OPEN', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'];
  protected readonly highlightId = signal<number | null>(null);
  protected readonly formOpen = signal(false);
  protected readonly editing = signal<Incident | null>(null);
  protected readonly confirm = signal<{ action: 'complete' | 'cancel'; incident: Incident } | null>(null);
  protected form: IncidentRequest = emptyForm();

  constructor() {
    this.store.load();
    this.store.loadColleagues();

    // Neue Benachrichtigungen aktualisieren die Liste, ohne zu stören.
    effect(() => {
      this.notifications.changeTick();
      untracked(() => this.store.load());
    });

    // Klick auf Benachrichtigung: zur Zeile springen und hervorheben.
    this.route.queryParamMap.subscribe((params) => {
      const id = Number(params.get('highlight'));
      if (!id) return;
      this.store.search.set('');
      this.store.statusFilter.set('');
      this.store.assigneeFilter.set('');
      this.highlightId.set(id);
      this.focusRow(id);
      setTimeout(() => this.highlightId.set(null), 8000);
    });
  }

  protected editable(i: Incident) {
    return i.status === 'OPEN' || i.status === 'IN_PROGRESS';
  }

  protected readOnly() {
    const e = this.editing();
    return !!e && !this.editable(e);
  }

  protected dialogTitle() {
    const e = this.editing();
    return e ? (this.editable(e) ? `Incident #${e.id} bearbeiten` : `Incident #${e.id} – Details`) : 'Neuer Incident';
  }

  protected openCreate() {
    this.editing.set(null);
    this.form = emptyForm();
    this.formOpen.set(true);
  }

  protected openEdit(i: Incident) {
    this.editing.set(i);
    this.form = {
      insuranceCompany: i.insuranceCompany, insuranceNumber: i.insuranceNumber ?? '', claimNumber: i.claimNumber ?? '',
      accidentDate: i.accidentDate, accidentLocation: i.accidentLocation, damagedDescription: i.damagedDescription,
      vehicleRegistration: i.vehicleRegistration ?? '', vehicleManufacturer: i.vehicleManufacturer ?? '',
      vehicleModel: i.vehicleModel ?? '', description: i.description ?? '', assignedToId: i.assignedToId,
    };
    this.formOpen.set(true);
  }

  protected save() {
    this.store.save(this.editing()?.id ?? null, this.form, (i) => {
      this.formOpen.set(false);
      this.highlightId.set(i.id);
      this.focusRow(i.id);
      setTimeout(() => this.highlightId.set(null), 5000);
    });
  }

  protected ask(action: 'complete' | 'cancel', incident: Incident) {
    this.confirm.set({ action, incident });
  }

  protected doConfirm() {
    const c = this.confirm();
    if (c) c.action === 'complete' ? this.store.complete(c.incident.id) : this.store.cancel(c.incident.id);
    this.confirm.set(null);
  }

  private focusRow(id: number) {
    setTimeout(() => {
      const row = document.getElementById('incident-' + id);
      row?.scrollIntoView({ behavior: 'smooth', block: 'center' });
      row?.focus({ preventScroll: true });
    }, 400);
  }
}

