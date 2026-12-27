import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthStore } from '../core/auth.store';
import { UserAccount } from '../core/types';
import { AdminStore } from '../stores/admin.store';
import { IconComponent } from '../ui/icon.component';
import { ModalComponent } from '../ui/modal.component';
import { PageHeaderComponent } from '../ui/page-header.component';

@Component({
  selector: 'app-users',
  imports: [FormsModule, DatePipe, IconComponent, ModalComponent, PageHeaderComponent],
  template: `
    <app-page-header title="Benutzerverwaltung" [subtitle]="'Nur Benutzer der Abteilung ' + (auth.departmentName() || auth.departmentId() || '') + ' sind sichtbar und verwaltbar'">
      <button type="button" class="btn btn-primary" (click)="openCreate()"><app-icon name="plus" /> Benutzer anlegen</button>
    </app-page-header>

    <div class="table-wrap" [attr.aria-busy]="store.loading()">
      <table class="table">
        <caption class="sr-only">Benutzer der Abteilung</caption>
        <thead><tr><th scope="col">Benutzername</th><th scope="col">Name</th><th scope="col">E-Mail</th><th scope="col">Rolle</th><th scope="col">Vorgesetzte/r</th><th scope="col">Status</th><th scope="col">Letzte Anmeldung</th><th scope="col">Aktionen</th></tr></thead>
        <tbody>
          @for (u of store.users(); track u.id) {
            <tr>
              <th scope="row" class="font-medium">{{ u.username }}</th>
              <td>{{ u.firstName }} {{ u.lastName }}</td>
              <td>{{ u.email }}</td>
              <td>
                @if (u.admin) { <span class="badge bg-indigo-100 text-indigo-950">Administrator</span> }
                @if (u.manager) { <span class="badge bg-amber-100 text-amber-950">Führungskraft</span> }
                @if (!u.admin && !u.manager) { <span class="badge bg-slate-100 text-slate-900">Mitarbeiter/in</span> }
              </td>
              <td>{{ u.managerName || '–' }}</td>
              <td><span class="badge" [class]="u.enabled ? 'bg-emerald-100 text-emerald-950' : 'bg-red-100 text-red-950'">{{ u.enabled ? 'Aktiv' : 'Gesperrt' }}</span></td>
              <td>{{ u.lastLoginAt ? (u.lastLoginAt | date: 'dd.MM.yyyy HH:mm') : '–' }}</td>
              <td class="whitespace-nowrap">
                <button type="button" class="btn btn-sm mr-1" (click)="openEdit(u)" [attr.aria-label]="'Benutzer ' + u.username + ' bearbeiten'"><app-icon name="edit" [size]="16" /> Bearbeiten</button>
                <button type="button" class="btn btn-sm mr-1" (click)="openPassword(u)" [attr.aria-label]="'Passwort von ' + u.username + ' zurücksetzen'">Passwort</button>
                @if (u.employeeId !== auth.employeeId()) {
                  <button type="button" class="btn btn-sm" (click)="toggle(u)" [attr.aria-label]="(u.enabled ? 'Benutzer ' + u.username + ' sperren' : 'Benutzer ' + u.username + ' entsperren')">{{ u.enabled ? 'Sperren' : 'Entsperren' }}</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="8" class="py-8 text-center text-slate-600">Keine Benutzer.</td></tr>
          }
        </tbody>
      </table>
    </div>

    <app-modal [heading]="editing() ? 'Benutzer ' + editing()?.username + ' bearbeiten' : 'Neuen Benutzer anlegen'" [isOpen]="formOpen()" (closed)="formOpen.set(false)">
      <form class="grid gap-4 sm:grid-cols-2" (ngSubmit)="save()" ngNativeValidate>
        @if (!editing()) {
          <div class="field"><label class="label" for="u-name">Benutzername *</label><input id="u-name" class="input" name="un" autocomplete="off" [(ngModel)]="form.username" required minlength="3" /></div>
          <div class="field"><label class="label" for="u-pw">Startpasswort * (min. 8 Zeichen)</label><input id="u-pw" class="input" type="password" name="pw" autocomplete="new-password" [(ngModel)]="form.password" required minlength="8" /></div>
        }
        <div class="field"><label class="label" for="u-fn">Vorname *</label><input id="u-fn" class="input" name="fn" [(ngModel)]="form.firstName" required /></div>
        <div class="field"><label class="label" for="u-ln">Nachname *</label><input id="u-ln" class="input" name="ln" [(ngModel)]="form.lastName" required /></div>
        <div class="field sm:col-span-2"><label class="label" for="u-em">E-Mail *</label><input id="u-em" class="input" type="email" name="em" [(ngModel)]="form.email" required /></div>
        <label class="flex items-center gap-3 sm:col-span-2">
          <input type="checkbox" class="size-5" name="adm" [(ngModel)]="form.admin" [disabled]="editing()?.employeeId === auth.employeeId()" />
          Administrator (Benutzerverwaltung &amp; CSV-Import dieser Abteilung)
        </label>
        <label class="flex items-center gap-3 sm:col-span-2">
          <input type="checkbox" class="size-5" name="mgr" [(ngModel)]="form.manager" />
          Führungskraft (sieht Abwesenheiten des Teams und genehmigt Urlaub)
        </label>
        <div class="field sm:col-span-2">
          <label class="label" for="u-boss">Vorgesetzte/r</label>
          <select id="u-boss" class="input" name="boss" [(ngModel)]="form.managerId">
            <option [ngValue]="null">– keine/r –</option>
            @for (m of store.managers(); track m.employeeId) {
              @if (m.employeeId !== editing()?.employeeId) { <option [ngValue]="m.employeeId">{{ m.firstName }} {{ m.lastName }}</option> }
            }
          </select>
          <span class="hint">Die Führungskraft sieht Urlaub und Krankmeldungen dieser Person und genehmigt Urlaubsanträge.</span>
        </div>
        <div class="flex justify-end gap-3 sm:col-span-2">
          <button type="button" class="btn" (click)="formOpen.set(false)">Abbrechen</button>
          <button class="btn btn-primary">Speichern</button>
        </div>
      </form>
    </app-modal>

    <app-modal [heading]="'Passwort zurücksetzen: ' + (pwUser()?.username ?? '')" [isOpen]="!!pwUser()" (closed)="pwUser.set(null)">
      <form class="grid gap-4" (ngSubmit)="resetPassword()" ngNativeValidate>
        <div class="field"><label class="label" for="n-pw">Neues Passwort (min. 8 Zeichen)</label><input id="n-pw" class="input" type="password" name="npw" autocomplete="new-password" [(ngModel)]="newPassword" required minlength="8" /></div>
        <div class="flex justify-end gap-3"><button type="button" class="btn" (click)="pwUser.set(null)">Abbrechen</button><button class="btn btn-primary">Zurücksetzen</button></div>
      </form>
    </app-modal>
  `,
})
export class UsersPage {
  protected readonly auth = inject(AuthStore);
  protected readonly store = inject(AdminStore);
  protected readonly formOpen = signal(false);
  protected readonly editing = signal<UserAccount | null>(null);
  protected readonly pwUser = signal<UserAccount | null>(null);
  protected newPassword = '';
  protected form: { username: string; email: string; password: string; firstName: string; lastName: string; admin: boolean; manager: boolean; managerId: number | null } = this.emptyForm();

  constructor() {
    this.store.load();
  }

  private emptyForm() {
    return { username: '', email: '', password: '', firstName: '', lastName: '', admin: false, manager: false, managerId: null as number | null };
  }

  protected openCreate() {
    this.editing.set(null);
    this.form = this.emptyForm();
    this.formOpen.set(true);
  }

  protected openEdit(u: UserAccount) {
    this.editing.set(u);
    this.form = { username: u.username, email: u.email, password: '', firstName: u.firstName ?? '', lastName: u.lastName ?? '', admin: u.admin, manager: u.manager, managerId: u.managerId };
    this.formOpen.set(true);
  }

  protected save() {
    const u = this.editing();
    if (u) {
      const isSelf = u.employeeId === this.auth.employeeId();
      this.store.update(
        u.id,
        { firstName: this.form.firstName, lastName: this.form.lastName, email: this.form.email, admin: isSelf ? undefined : this.form.admin, manager: this.form.manager, managerId: this.form.managerId ?? undefined },
        `Benutzer „${u.username}“ wurde gespeichert.`,
        () => this.formOpen.set(false),
      );
    } else {
      this.store.create(this.form, () => this.formOpen.set(false));
    }
  }

  protected toggle(u: UserAccount) {
    this.store.update(u.id, { enabled: !u.enabled }, `Benutzer „${u.username}“ wurde ${u.enabled ? 'gesperrt' : 'entsperrt'}.`);
  }

  protected openPassword(u: UserAccount) {
    this.newPassword = '';
    this.pwUser.set(u);
  }

  protected resetPassword() {
    const u = this.pwUser();
    if (u) this.store.resetPassword(u.id, this.newPassword, () => this.pwUser.set(null));
  }
}

