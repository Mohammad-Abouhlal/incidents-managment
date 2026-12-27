import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL, CsvJobItem, CsvJobStatus, CsvOperation, IncidentImportResult } from '../core/types';
import { ToastStore } from '../core/toast.store';
import { errorMessage } from '../core/util';

/** Signal-Store für den CSV-Import (Mitarbeiter: Import/Update/Löschen, Incidents: Import). */
@Injectable({ providedIn: 'root' })
export class CsvStore {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastStore);
  private timer: ReturnType<typeof setInterval> | null = null;

  readonly job = signal<CsvJobStatus | null>(null);
  readonly items = signal<CsvJobItem[]>([]);
  readonly incidentResult = signal<IncidentImportResult | null>(null);
  readonly uploading = signal(false);
  readonly running = computed(() => {
    const status = this.job()?.status;
    return this.uploading() || status === 'UPLOADED' || status === 'STARTED' || status === 'IN_PROGRESS';
  });
  readonly errors = computed(() => this.items().filter((i) => i.result === 'ERROR'));

  /** Mitarbeiter-Import als Batch-Job; der Status wird abgefragt. */
  upload(operation: CsvOperation, file: File) {
    this.reset();
    const form = new FormData();
    form.append('file', file);
    this.uploading.set(true);
    this.http.post<void>(`${API_URL}/${operation}`, form, { observe: 'response' }).subscribe({
      next: (response) => {
        const location = response.headers.get('Location') ?? '';
        const id = location.split('/').filter(Boolean).pop();
        this.uploading.set(false);
        if (!id) {
          this.toast.error('Der Import wurde gestartet, die Job-ID fehlt jedoch.');
          return;
        }
        this.toast.success('Datei wurde hochgeladen. Verarbeitung läuft …');
        this.poll(id);
      },
      error: (e) => {
        this.uploading.set(false);
        this.toast.error(errorMessage(e, 'Datei konnte nicht verarbeitet werden.'));
      },
    });
  }

  /** Incident-Import: synchron, Ergebnis enthält Zeilenfehler. */
  uploadIncidents(file: File) {
    this.reset();
    const form = new FormData();
    form.append('file', file);
    this.uploading.set(true);
    this.http.post<IncidentImportResult>(`${API_URL}/api/incidents/import`, form).subscribe({
      next: (result) => {
        this.uploading.set(false);
        this.incidentResult.set(result);
        if (result.errors.length === 0) this.toast.success(`${result.imported} Incidents wurden importiert.`);
        else this.toast.error(`${result.imported} von ${result.total} Zeilen importiert, ${result.errors.length} Fehler.`);
      },
      error: (e) => {
        this.uploading.set(false);
        this.toast.error(errorMessage(e, 'Incident-Datei konnte nicht verarbeitet werden.'));
      },
    });
  }

  reset() {
    this.stop();
    this.job.set(null);
    this.items.set([]);
    this.incidentResult.set(null);
  }

  private poll(id: string) {
    this.stop();
    const tick = () =>
      this.http.get<CsvJobStatus>(`${API_URL}/jobs/${id}`).subscribe({
        next: (status) => {
          this.job.set(status);
          if (status.status === 'FINISHED' || status.status === 'ERROR') {
            this.stop();
            this.loadItems(id);
            if (status.status === 'FINISHED') this.toast.success(`Verarbeitung abgeschlossen: ${status.processed} Datensätze.`);
            else this.toast.error(status.errorMessage || 'Die Verarbeitung ist fehlgeschlagen.');
          }
        },
        error: () => this.stop(),
      });
    tick();
    this.timer = setInterval(tick, 1500);
  }

  private loadItems(id: string) {
    this.http.get<CsvJobItem[]>(`${API_URL}/jobs/${id}/items`).subscribe({ next: (i) => this.items.set(i), error: () => {} });
  }

  private stop() {
    if (this.timer) clearInterval(this.timer);
    this.timer = null;
  }
}

