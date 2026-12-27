import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthStore } from '../core/auth.store';
import { IconComponent } from '../ui/icon.component';

@Component({
  selector: 'app-login',
  imports: [FormsModule, IconComponent],
  template: `
    <main class="grid min-h-screen lg:grid-cols-[1.1fr_1fr]">
      <section class="relative hidden overflow-hidden bg-gradient-to-br from-indigo-950 via-indigo-900 to-indigo-800 p-12 text-indigo-50 lg:flex lg:flex-col lg:justify-between" aria-hidden="true">
        <div class="absolute -right-24 -top-24 size-96 rounded-full bg-gold-400/15 blur-3xl"></div>
        <div class="absolute -bottom-32 -left-16 size-96 rounded-full bg-indigo-500/20 blur-3xl"></div>
        <div class="relative flex items-center gap-3">
          <span class="brand-mark"><app-icon name="shield" [size]="22" /></span>
          <span class="font-display text-2xl font-bold tracking-wide text-white">Aegis Claims</span>
        </div>
        <div class="relative max-w-lg">
          <p class="mb-4 text-sm uppercase tracking-[0.25em] text-gold-300">Versicherungs-Schadenmanagement</p>
          <p class="font-display text-4xl font-semibold leading-tight text-white">Jeder Schaden in der richtigen Abteilung – schnell, sicher, nachvollziehbar.</p>
          <ul class="mt-8 space-y-3 text-indigo-100">
            <li class="flex items-center gap-3"><app-icon name="check" /> Abteilungsgenaue Datentrennung</li>
            <li class="flex items-center gap-3"><app-icon name="check" /> Benachrichtigungen in Echtzeit</li>
            <li class="flex items-center gap-3"><app-icon name="check" /> Zeiterfassung, Urlaub &amp; Anwesenheit</li>
          </ul>
        </div>
        <p class="relative text-xs text-indigo-300">© Aegis Claims · Vertrauliche Unternehmensanwendung</p>
      </section>

      <section class="grid place-items-center p-6">
      <form class="w-full max-w-md space-y-5 rounded-3xl border border-slate-200 bg-white p-8 shadow-xl sm:p-10" (ngSubmit)="submit()" aria-labelledby="login-title">
        <div>
          <h1 id="login-title" class="text-3xl font-bold text-indigo-950">Willkommen zurück</h1>
          <p class="mt-1 text-slate-600">Bitte melden Sie sich an, um fortzufahren.</p>
        </div>

        <div class="field">
          <label class="label" for="username">Benutzername oder E-Mail</label>
          <input id="username" class="input" name="username" autocomplete="username" [(ngModel)]="username" required autofocus placeholder="vorname.nachname" />
        </div>
        <div class="field">
          <label class="label" for="password">Passwort</label>
          <div class="flex gap-2">
            <input id="password" class="input" name="password" [type]="show() ? 'text' : 'password'" autocomplete="current-password" [(ngModel)]="password" required />
            <button type="button" class="btn" (click)="show.set(!show())" [attr.aria-pressed]="show()">{{ show() ? 'Verbergen' : 'Anzeigen' }}</button>
          </div>
        </div>

        <p role="alert" class="min-h-5 text-sm font-semibold text-red-700">{{ error() }}</p>

        <button class="btn btn-primary w-full" [disabled]="loading()">{{ loading() ? 'Anmeldung läuft …' : 'Anmelden' }}</button>
        <p class="text-xs text-slate-600">Konten werden ausschließlich von Administratoren der jeweiligen Abteilung angelegt.</p>
      </form>
      </section>
    </main>
  `,
})
export class LoginPage {
  private readonly auth = inject(AuthStore);
  private readonly router = inject(Router);
  protected username = '';
  protected password = '';
  protected readonly show = signal(false);
  protected readonly error = signal('');
  protected readonly loading = signal(false);

  protected submit() {
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: () => {
        this.error.set('Anmeldung fehlgeschlagen. Bitte Zugangsdaten prüfen.');
        this.loading.set(false);
      },
    });
  }
}

