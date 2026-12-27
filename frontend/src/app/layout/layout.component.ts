import { DatePipe } from '@angular/common';
import { Component, ElementRef, HostListener, computed, effect, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { AuthStore } from '../core/auth.store';
import { ToastStore } from '../core/toast.store';
import { AppNotification } from '../core/types';
import { LeaveStore } from '../stores/leave.store';
import { NotificationStore } from '../stores/notification.store';
import { IconComponent, IconName } from '../ui/icon.component';

interface NavItem {
  path: string;
  label: string;
  icon: IconName;
  admin?: boolean;
}

const NAV: NavItem[] = [
  { path: '/dashboard', label: 'Übersicht', icon: 'home' },
  { path: '/time', label: 'Zeiterfassung', icon: 'clock' },
  { path: '/leave', label: 'Urlaub', icon: 'sun' },
  { path: '/sick', label: 'Krankmeldung', icon: 'heart' },
  { path: '/attendance', label: 'Anwesenheit', icon: 'presence' },
  { path: '/holidays', label: 'Feiertage', icon: 'calendar' },
  { path: '/incidents', label: 'Incidents', icon: 'alert' },
  { path: '/users', label: 'Benutzer', icon: 'shield', admin: true },
  { path: '/import', label: 'CSV-Import', icon: 'upload', admin: true },
];

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, DatePipe, IconComponent],
  template: `
    <a class="skip-link" href="#main" (click)="focusMain($event)">Zum Hauptinhalt springen</a>

    <div class="flex min-h-screen">
      <!-- Seitennavigation -->
      <aside
        class="fixed inset-y-0 left-0 z-30 flex w-72 transform flex-col bg-gradient-to-b from-indigo-950 via-indigo-950 to-indigo-900 text-indigo-50 shadow-2xl transition-transform md:sticky md:top-0 md:h-screen md:translate-x-0"
        [class.-translate-x-full]="!menuOpen()"
      >
        <div class="flex h-20 items-center gap-3 px-6">
          <span class="brand-mark"><app-icon name="shield" [size]="22" /></span>
          <div class="leading-tight">
            <div class="font-display text-xl font-bold tracking-wide text-white">Aegis Claims</div>
            <div class="text-xs uppercase tracking-[0.18em] text-gold-300">Schadenmanagement</div>
          </div>
        </div>
        <nav aria-label="Hauptnavigation" class="flex-1 overflow-y-auto px-4 py-2">
          <ul class="space-y-1">
            @for (item of navItems(); track item.path) {
              <li>
                <a
                  [routerLink]="item.path"
                  routerLinkActive="nav-link-active"
                  ariaCurrentWhenActive="page"
                  class="nav-link"
                  (click)="menuOpen.set(false)"
                >
                  <app-icon [name]="item.icon" />
                  <span class="flex-1">{{ item.label }}</span>
                  @if (item.path === '/leave' && leave.pendingCount() > 0) {
                    <span class="badge bg-gold-400 text-indigo-950">
                      {{ leave.pendingCount() }}<span class="sr-only"> offene Genehmigungen</span>
                    </span>
                  }
                </a>
              </li>
            }
          </ul>
        </nav>
        <div class="m-4 flex items-center gap-3 rounded-2xl bg-white/10 p-3">
          <span class="grid size-11 shrink-0 place-items-center rounded-full bg-gold-400 font-bold text-indigo-950" aria-hidden="true">{{ auth.initials() }}</span>
          <div class="min-w-0 leading-tight">
            <div class="truncate font-semibold text-white">{{ auth.displayName() }}</div>
            <div class="truncate text-xs text-indigo-200">{{ auth.roleLabel() }}</div>
          </div>
        </div>
      </aside>
      @if (menuOpen()) {
        <div class="fixed inset-0 z-20 bg-indigo-950/60 md:hidden" (click)="menuOpen.set(false)" aria-hidden="true"></div>
      }

      <div class="flex min-w-0 flex-1 flex-col">
        <header class="sticky top-0 z-10 flex h-16 items-center justify-between gap-4 border-b border-slate-200 bg-white/85 px-4 backdrop-blur md:px-8">
          <button type="button" class="btn-icon md:hidden" (click)="menuOpen.set(!menuOpen())" [attr.aria-expanded]="menuOpen()" aria-label="Menü">
            <app-icon name="menu" />
          </button>
          <p class="hidden text-sm text-slate-600 md:block">
            <span class="font-display text-base font-semibold text-slate-900">{{ auth.departmentName() || 'Abteilung ' + (auth.departmentId() ?? '–') }}</span>
            <span class="mx-2 text-slate-400" aria-hidden="true">|</span>
            <span class="badge bg-indigo-100 text-indigo-900">{{ auth.roleLabel() }}</span>
          </p>

          <div class="flex items-center gap-2">
            <!-- Benachrichtigungen -->
            <div class="relative">
              <button
                type="button"
                class="btn-icon relative"
                aria-haspopup="true"
                [attr.aria-expanded]="open()"
                [attr.aria-label]="'Benachrichtigungen, ' + notifications.unreadCount() + ' ungelesen'"
                (click)="toggle()"
              >
                <app-icon name="bell" [size]="22" />
                @if (notifications.unreadCount() > 0) {
                  <span class="absolute -right-0.5 -top-0.5 grid min-w-5 place-items-center rounded-full bg-red-600 px-1 text-xs font-bold leading-5 text-white" aria-hidden="true">
                    {{ notifications.unreadCount() > 99 ? '99+' : notifications.unreadCount() }}
                  </span>
                }
              </button>

              @if (open()) {
                <div class="absolute right-0 mt-2 w-[min(24rem,calc(100vw-2rem))] rounded-2xl border border-slate-200 bg-white shadow-xl" role="region" aria-label="Neue Benachrichtigungen">
                  <div class="flex items-center justify-between border-b border-slate-200 px-4 py-3">
                    <h2 class="font-semibold">Neue Benachrichtigungen</h2>
                    <button type="button" class="text-sm font-semibold text-indigo-800 underline" (click)="readAll()">Alle als gelesen markieren</button>
                  </div>
                  <ul class="max-h-96 overflow-auto">
                    @for (n of unread(); track n.id) {
                      <li>
                        <button type="button" class="w-full border-b border-slate-100 px-4 py-3 text-left hover:bg-slate-50" (click)="openNotification(n)">
                          <span class="block font-semibold">{{ n.title }}</span>
                          <span class="block text-sm text-slate-700">{{ n.message }}</span>
                          <span class="block text-xs text-slate-600">{{ n.createdAt | date: 'dd.MM.yyyy HH:mm' }} · zum Incident springen</span>
                        </button>
                      </li>
                    } @empty {
                      <li class="px-4 py-8 text-center text-slate-600">Keine neuen Benachrichtigungen</li>
                    }
                  </ul>
                </div>
              }
            </div>

            <span class="hidden text-sm font-semibold sm:inline">{{ auth.username() }}</span>
            <button type="button" class="btn btn-sm" (click)="auth.logout()"><app-icon name="logout" [size]="18" /> Abmelden</button>
          </div>
        </header>

        <main id="main" tabindex="-1" class="mx-auto w-full max-w-7xl flex-1 p-4 outline-none md:p-8">
          <router-outlet />
        </main>
      </div>
    </div>

    <!-- Rückmeldungen für Screenreader und Sehende -->
    <div class="fixed bottom-4 right-4 z-50 flex w-[min(24rem,calc(100vw-2rem))] flex-col gap-2">
      @for (t of toast.toasts(); track t.id) {
        <div
          [attr.role]="t.kind === 'error' ? 'alert' : 'status'"
          class="flex items-start justify-between gap-3 rounded-xl border px-4 py-3 shadow-lg"
          [class]="t.kind === 'error' ? 'border-red-700 bg-red-50 text-red-950' : 'border-emerald-700 bg-emerald-50 text-emerald-950'"
        >
          <span>{{ t.text }}</span>
          <button type="button" class="btn-icon -m-2 size-8" (click)="toast.dismiss(t.id)" aria-label="Meldung schließen"><app-icon name="x" [size]="16" /></button>
        </div>
      }
    </div>
    <p class="sr-only" aria-live="polite">{{ liveMessage() }}</p>
  `,
})
export class LayoutComponent {
  protected readonly auth = inject(AuthStore);
  protected readonly notifications = inject(NotificationStore);
  protected readonly leave = inject(LeaveStore);
  protected readonly toast = inject(ToastStore);
  private readonly router = inject(Router);
  private readonly host = inject(ElementRef<HTMLElement>);

  protected readonly menuOpen = signal(false);
  protected readonly open = signal(false);
  protected readonly liveMessage = signal('');
  protected readonly navItems = computed(() => NAV.filter((n) => !n.admin || this.auth.isAdmin()));
  protected readonly unread = computed(() => this.notifications.notifications().filter((n) => !n.readAt));

  constructor() {
    if (this.auth.isManager()) this.leave.loadPending();
    let previous = 0;
    effect(() => {
      const count = this.notifications.unreadCount();
      if (count > previous) this.liveMessage.set(`${count} ungelesene Benachrichtigung${count === 1 ? '' : 'en'}`);
      previous = count;
    });
    this.router.events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe(() => {
      if (this.auth.isManager()) this.leave.loadPending();
      // Fokus auf die Seitenüberschrift setzen, damit Screenreader den Seitenwechsel ansagen.
      setTimeout(() => (document.getElementById('page-title') ?? document.getElementById('main'))?.focus({ preventScroll: true }), 50);
    });
  }

  protected toggle() {
    const next = !this.open();
    this.open.set(next);
    if (next) this.notifications.loadList();
  }

  protected openNotification(n: AppNotification) {
    this.notifications.markRead(n.id).subscribe(() => {
      this.notifications.refresh();
      this.notifications.loadList();
    });
    this.open.set(false);
    this.router.navigate(['/incidents'], { queryParams: { highlight: n.incidentId, t: Date.now() } });
  }

  protected readAll() {
    this.notifications.markAllRead().subscribe(() => {
      this.notifications.refresh();
      this.notifications.loadList();
    });
  }

  protected focusMain(event: Event) {
    event.preventDefault();
    document.getElementById('main')?.focus();
  }

  @HostListener('document:keydown.escape')
  onEscape() {
    this.open.set(false);
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent) {
    const bell = (this.host.nativeElement as HTMLElement).querySelector('[aria-haspopup="true"]')?.parentElement;
    if (this.open() && bell && !bell.contains(event.target as Node)) this.open.set(false);
  }
}

