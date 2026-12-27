import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL, Colleague, Incident, IncidentRequest, IncidentStatus } from '../core/types';
import { ToastStore } from '../core/toast.store';
import { errorMessage } from '../core/util';

/** Signal-Store für Incidents inkl. Suche und Filter (rein clientseitig, sofort). */
@Injectable({ providedIn: 'root' })
export class IncidentStore {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastStore);
  private readonly base = `${API_URL}/api/incidents`;

  readonly incidents = signal<Incident[]>([]);
  readonly colleagues = signal<Colleague[]>([]);
  readonly loading = signal(false);

  readonly search = signal('');
  readonly statusFilter = signal<IncidentStatus | ''>('');
  readonly assigneeFilter = signal<number | 'NONE' | ''>('');

  readonly filtered = computed(() => {
    const q = this.search().trim().toLowerCase();
    const status = this.statusFilter();
    const assignee = this.assigneeFilter();
    return this.incidents().filter((i) => {
      if (status && i.status !== status) return false;
      if (assignee === 'NONE' && i.assignedToId !== null) return false;
      if (typeof assignee === 'number' && i.assignedToId !== assignee) return false;
      if (!q) return true;
      return [i.id, i.insuranceCompany, i.insuranceNumber, i.claimNumber, i.accidentLocation, i.damagedDescription, i.vehicleRegistration, i.vehicleManufacturer, i.vehicleModel, i.description]
        .some((v) => v != null && String(v).toLowerCase().includes(q));
    });
  });

  readonly openCount = computed(() => this.incidents().filter((i) => i.status === 'OPEN' || i.status === 'IN_PROGRESS').length);

  load() {
    this.loading.set(true);
    this.http.get<Incident[]>(this.base).subscribe({
      next: (list) => {
        this.incidents.set(list);
        this.loading.set(false);
      },
      error: (e) => {
        this.loading.set(false);
        this.toast.error(errorMessage(e, 'Incidents konnten nicht geladen werden.'));
      },
    });
  }

  loadColleagues() {
    this.http.get<Colleague[]>(`${this.base}/colleagues`).subscribe({ next: (c) => this.colleagues.set(c), error: () => {} });
  }

  colleagueName(id: number | null): string {
    return id == null ? '' : (this.colleagues().find((c) => c.id === id)?.name ?? `#${id}`);
  }

  save(id: number | null, body: IncidentRequest, onDone?: (i: Incident) => void) {
    const request = id == null ? this.http.post<Incident>(this.base, body) : this.http.put<Incident>(`${this.base}/${id}`, body);
    request.subscribe({
      next: (i) => {
        this.toast.success(id == null ? `Incident #${i.id} wurde angelegt.` : `Incident #${i.id} wurde gespeichert.`);
        this.load();
        onDone?.(i);
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }

  assign(id: number, employeeId: number) {
    this.http.post<Incident>(`${this.base}/${id}/assign/${employeeId}`, {}).subscribe({
      next: () => {
        this.toast.success(`Bearbeiter für Incident #${id} wurde zugewiesen.`);
        this.load();
      },
      error: (e) => {
        this.toast.error(errorMessage(e));
        this.load();
      },
    });
  }

  complete(id: number) {
    this.http.post<Incident>(`${this.base}/${id}/complete`, {}).subscribe({
      next: () => {
        this.toast.success(`Incident #${id} wurde abgeschlossen.`);
        this.load();
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }

  cancel(id: number) {
    this.http.post<Incident>(`${this.base}/${id}/cancel`, {}).subscribe({
      next: () => {
        this.toast.success(`Incident #${id} wurde storniert.`);
        this.load();
      },
      error: (e) => this.toast.error(errorMessage(e)),
    });
  }
}

