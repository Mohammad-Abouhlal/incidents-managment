import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CsvOperation } from '../core/types';
import { CsvStore } from '../stores/csv.store';
import { IconComponent } from '../ui/icon.component';
import { PageHeaderComponent } from '../ui/page-header.component';

type DataType = 'employees' | 'incidents';

const EMPLOYEE_HEADERS = ['id', 'personalNumber', 'firstName', 'lastName', 'email', 'department', 'salary', 'dateOfJoining', 'status', 'address', 'phoneNumber', 'jobTitle', 'birthDate'];
const INCIDENT_HEADERS = ['insuranceCompany', 'insuranceNumber', 'claimNumber', 'accidentDate', 'accidentLocation', 'damagedDescription', 'vehicleRegistration', 'vehicleManufacturer', 'vehicleModel', 'description', 'assignedToEmail'];

interface OperationInfo {
  key: CsvOperation;
  title: string;
  text: string;
  columns: string;
  sample: string;
}

const OPERATIONS: OperationInfo[] = [
  {
    key: 'import',
    title: 'Neu importieren',
    text: 'Legt neue Mitarbeiter an. Alle 13 Spalten in fester Reihenfolge.',
    columns: EMPLOYEE_HEADERS.join(', '),
    sample: EMPLOYEE_HEADERS.join(',') + '\n9001,P-9001,Maria,Beispiel,maria.beispiel@versicherung-demo.de,Kundenservice,48000,2024-03-01,Active,Hauptstr. 1 Berlin,030123456,Sachbearbeiterin,1990-05-17\n',
  },
  {
    key: 'update',
    title: 'Aktualisieren',
    text: 'Ändert vorhandene Mitarbeiter. id und personalNumber sind Pflicht, weitere Spalten optional.',
    columns: 'id, personalNumber + beliebige weitere Spalten',
    sample: 'id,personalNumber,jobTitle,phoneNumber\n9001,P-9001,Teamleiterin,030987654\n',
  },
  {
    key: 'delete',
    title: 'Löschen',
    text: 'Entfernt Mitarbeiter. Nur die Spalten id und personalNumber.',
    columns: 'id, personalNumber',
    sample: 'id,personalNumber\n9001,P-9001\n',
  },
];

const INCIDENT_SAMPLE =
  INCIDENT_HEADERS.join(',') +
  '\nAllianz,V-123456,SCH-2026-0001,2026-11-30,"A100 Höhe Tempelhofer Damm, Berlin","Stoßstange und Scheinwerfer vorne links",B-AB 1234,Volkswagen,Golf,Auffahrunfall bei Dunkelheit,\n' +
  'HUK-COBURG,V-987654,,2026-12-02,Hamburg Elbchaussee 12,Garagentor beschädigt,HH-XY 777,BMW,320d,,\n';

@Component({
  selector: 'app-csv-import',
  imports: [FormsModule, IconComponent, PageHeaderComponent],
  template: `
    <app-page-header title="CSV-Import" subtitle="Mitarbeiter oder Incidents per Datei importieren" />

    <section class="card mb-6" aria-labelledby="type-h">
      <h2 id="type-h" class="card-title">1. Datentyp wählen</h2>
      <div class="field max-w-md">
        <label class="label" for="data-type">Was möchten Sie importieren?</label>
        <select id="data-type" class="input" name="dataType" [ngModel]="dataType()" (ngModelChange)="selectType($event)">
          <option value="employees">Mitarbeiter</option>
          <option value="incidents">Incidents (Schadenfälle)</option>
        </select>
        <span class="hint">
          @if (dataType() === 'incidents') { Incidents werden in Ihrer Abteilung angelegt. Sie sind danach für alle Kolleginnen und Kollegen der Abteilung sichtbar. }
          @else { Mitarbeiterdaten werden als Stapelverarbeitung (Batch) importiert, aktualisiert oder gelöscht. }
        </span>
      </div>
    </section>

    <div class="grid gap-6 lg:grid-cols-[22rem_1fr]">
      <section class="card" aria-labelledby="op-h">
        @if (dataType() === 'employees') {
          <h2 id="op-h" class="card-title">2. Vorgang wählen</h2>
          <div role="radiogroup" aria-labelledby="op-h" class="grid gap-2">
            @for (o of operations; track o.key) {
              <label class="choice" [class.choice-active]="operation() === o.key">
                <input type="radio" name="op" class="sr-only" [value]="o.key" [checked]="operation() === o.key" (change)="operation.set(o.key)" />
                <span class="font-semibold">{{ o.title }}</span>
                <span class="text-sm text-slate-600">{{ o.text }}</span>
              </label>
            }
          </div>
        } @else {
          <h2 id="op-h" class="card-title">2. Dateiformat</h2>
          <p class="text-sm text-slate-700">Jede Zeile legt einen neuen Incident an. Gültige Zeilen werden importiert, fehlerhafte Zeilen werden im Ergebnis aufgelistet.</p>
          <ul class="mt-3 list-disc space-y-1 pl-5 text-sm text-slate-700">
            <li><strong>Pflicht:</strong> insuranceCompany, accidentDate (JJJJ-MM-TT), accidentLocation, damagedDescription</li>
            <li><strong>Optional:</strong> insuranceNumber, claimNumber, vehicleRegistration, vehicleManufacturer, vehicleModel, description</li>
            <li><strong>assignedToEmail:</strong> E-Mail eines Kollegen Ihrer Abteilung als Bearbeiter</li>
          </ul>
        }
        <p class="mt-4 text-sm text-slate-600"><strong>Spalten:</strong> {{ columns() }}</p>
        <button type="button" class="btn btn-sm mt-3" (click)="downloadTemplate()"><app-icon name="download" [size]="16" /> Vorlage herunterladen</button>
      </section>

      <section class="card" aria-labelledby="up-h">
        <h2 id="up-h" class="card-title">3. Datei hochladen</h2>
        <div
          class="dropzone"
          [class.dropzone-over]="dragging()"
          (dragover)="$event.preventDefault(); dragging.set(true)"
          (dragleave)="dragging.set(false)"
          (drop)="onDrop($event)"
        >
          <app-icon name="upload" [size]="32" />
          <p class="font-semibold">CSV-Datei hierher ziehen</p>
          <p class="text-sm text-slate-600">oder</p>
          <label class="btn btn-sm cursor-pointer" for="csv-file">Datei auswählen</label>
          <input id="csv-file" class="sr-only" type="file" accept=".csv,text/csv" (change)="onPick($event)" />
        </div>

        <p class="mt-3 min-h-6" aria-live="polite">
          @if (file(); as f) { Ausgewählt: <strong>{{ f.name }}</strong> ({{ (f.size / 1024).toFixed(1) }} KB) }
        </p>

        <div class="mt-2 flex gap-3">
          <button type="button" class="btn btn-primary" [disabled]="!file() || store.running()" (click)="start()">
            <app-icon name="upload" /> {{ store.running() ? 'Wird verarbeitet …' : startLabel() }}
          </button>
          <button type="button" class="btn" [disabled]="store.running()" (click)="clear()">Zurücksetzen</button>
        </div>
      </section>
    </div>

    @if (store.incidentResult(); as r) {
      <section class="card mt-6" aria-labelledby="ires-h" aria-live="polite">
        <h2 id="ires-h" class="card-title">4. Ergebnis</h2>
        <div class="flex flex-wrap items-center gap-4">
          <span class="badge" [class]="r.errors.length ? 'bg-amber-100 text-amber-950' : 'bg-emerald-100 text-emerald-950'">{{ r.errors.length ? '⚠ Teilweise importiert' : '✓ Vollständig importiert' }}</span>
          <span>{{ r.imported }} von {{ r.total }} Zeilen importiert</span>
          @if (r.errors.length) { <span class="font-semibold text-red-800">{{ r.errors.length }} Fehler</span> }
        </div>
        @if (r.errors.length) {
          <div class="table-wrap mt-4">
            <table class="table">
              <caption class="sr-only">Fehlerhafte Zeilen</caption>
              <thead><tr><th scope="col">Zeile</th><th scope="col">Fehler</th></tr></thead>
              <tbody>
                @for (e of r.errors; track e.row) {
                  <tr><th scope="row">{{ e.row }}</th><td>{{ e.message }}</td></tr>
                }
              </tbody>
            </table>
          </div>
        }
      </section>
    }

    @if (store.job(); as job) {
      <section class="card mt-6" aria-labelledby="res-h" aria-live="polite">
        <h2 id="res-h" class="card-title">4. Ergebnis</h2>
        <div class="flex flex-wrap items-center gap-4">
          <span class="badge" [class]="badge(job.status)">{{ statusLabel(job.status) }}</span>
          <span>{{ job.processed }} Datensätze verarbeitet</span>
          @if (store.errors().length) { <span class="font-semibold text-red-800">{{ store.errors().length }} Fehler</span> }
        </div>
        @if (job.errorMessage) { <p role="alert" class="mt-3 font-semibold text-red-800">{{ job.errorMessage }}</p> }

        @if (store.items().length) {
          <div class="table-wrap mt-4">
            <table class="table">
              <caption class="sr-only">Ergebnis je Datensatz</caption>
              <thead><tr><th scope="col">Zeile</th><th scope="col">Personalnr.</th><th scope="col">Ergebnis</th><th scope="col">Hinweis</th></tr></thead>
              <tbody>
                @for (i of store.items(); track i.id) {
                  <tr>
                    <td>{{ i.rowNumber ?? '–' }}</td>
                    <th scope="row" class="font-medium">{{ i.personalNumber ?? '–' }}</th>
                    <td><span class="badge" [class]="i.result === 'ERROR' ? 'bg-red-100 text-red-950' : 'bg-emerald-100 text-emerald-950'">{{ i.result === 'ERROR' ? '✕ Fehler' : '✓ ' + (i.result ?? 'OK') }}</span></td>
                    <td>{{ i.message?.text || i.message?.reason || i.message?.exceptionName || '' }}</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </section>
    }
  `,
})
export class CsvImportPage {
  protected readonly store = inject(CsvStore);
  protected readonly operations = OPERATIONS;
  protected readonly dataType = signal<DataType>('employees');
  protected readonly operation = signal<CsvOperation>('import');
  protected readonly file = signal<File | null>(null);
  protected readonly dragging = signal(false);
  protected readonly current = computed(() => OPERATIONS.find((o) => o.key === this.operation())!);
  protected readonly columns = computed(() => (this.dataType() === 'incidents' ? INCIDENT_HEADERS.join(', ') : this.current().columns));
  protected readonly startLabel = computed(() => (this.dataType() === 'incidents' ? 'Incidents importieren' : this.current().title + ' starten'));

  protected selectType(type: DataType) {
    this.dataType.set(type);
    this.clear();
  }

  protected onPick(event: Event) {
    const input = event.target as HTMLInputElement;
    this.file.set(input.files?.[0] ?? null);
  }

  protected onDrop(event: DragEvent) {
    event.preventDefault();
    this.dragging.set(false);
    const f = event.dataTransfer?.files?.[0];
    if (f) this.file.set(f);
  }

  protected start() {
    const f = this.file();
    if (!f) return;
    if (this.dataType() === 'incidents') this.store.uploadIncidents(f);
    else this.store.upload(this.operation(), f);
  }

  protected clear() {
    this.file.set(null);
    this.store.reset();
  }

  protected downloadTemplate() {
    const incidents = this.dataType() === 'incidents';
    const blob = new Blob(['\uFEFF' + (incidents ? INCIDENT_SAMPLE : this.current().sample)], { type: 'text/csv;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = incidents ? 'incidents-vorlage.csv' : `mitarbeiter-${this.operation()}-vorlage.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }

  protected statusLabel(s: string) {
    return ({ UPLOADED: 'Hochgeladen', STARTED: 'Gestartet', IN_PROGRESS: 'In Bearbeitung', FINISHED: '✓ Abgeschlossen', ERROR: '✕ Fehlgeschlagen' } as Record<string, string>)[s] ?? s;
  }

  protected badge(s: string) {
    return s === 'FINISHED' ? 'bg-emerald-100 text-emerald-950' : s === 'ERROR' ? 'bg-red-100 text-red-950' : 'bg-amber-100 text-amber-950';
  }
}

