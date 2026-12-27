import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AttendanceStore } from '../stores/attendance.store';
import { PageHeaderComponent } from '../ui/page-header.component';

const STATES: [string, string][] = [
  ['BADEN_WUERTTEMBERG', 'Baden-Württemberg'], ['BAYERN', 'Bayern'], ['BERLIN', 'Berlin'], ['BRANDENBURG', 'Brandenburg'],
  ['BREMEN', 'Bremen'], ['HAMBURG', 'Hamburg'], ['HESSEN', 'Hessen'], ['MECKLENBURG_VORPOMMERN', 'Mecklenburg-Vorpommern'],
  ['NIEDERSACHEN', 'Niedersachsen'], ['NORDRHEIN_WESTFALEN', 'Nordrhein-Westfalen'], ['RHEINLAND_PFALZ', 'Rheinland-Pfalz'],
  ['SAARLAND', 'Saarland'], ['SACHSEN', 'Sachsen'], ['SACHSEN_ANHALT', 'Sachsen-Anhalt'],
  ['SCHLESWIG_HOLSTEIN', 'Schleswig-Holstein'], ['THUERINGEN', 'Thüringen'],
];

@Component({
  selector: 'app-holidays',
  imports: [FormsModule, DatePipe, PageHeaderComponent],
  template: `
    <app-page-header title="Feiertage" subtitle="Gesetzliche Feiertage nach Bundesland">
      <div class="field">
        <label class="label" for="state">Bundesland</label>
        <select id="state" class="input" [ngModel]="state()" (ngModelChange)="state.set($event); load()">
          @for (s of states; track s[0]) { <option [value]="s[0]">{{ s[1] }}</option> }
        </select>
      </div>
      <div class="field">
        <label class="label" for="year">Jahr</label>
        <input id="year" class="input w-28" type="number" min="2000" max="2100" [ngModel]="year()" (ngModelChange)="year.set($event); load()" />
      </div>
    </app-page-header>

    <div class="table-wrap">
      <table class="table">
        <caption class="sr-only">Feiertage im gewählten Bundesland und Jahr</caption>
        <thead><tr><th scope="col">Datum</th><th scope="col">Feiertag</th><th scope="col">Art</th></tr></thead>
        <tbody>
          @for (h of store.holidays(); track h.id) {
            <tr>
              <th scope="row" class="font-medium">{{ h.date | date: 'EEEE, dd.MM.yyyy' }}</th>
              <td>{{ h.name }}</td>
              <td><span class="badge bg-slate-100 text-slate-800">{{ type(h.holidayType) }}</span></td>
            </tr>
          } @empty {
            <tr><td colspan="3" class="py-8 text-center text-slate-600">Keine Feiertage geladen.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class HolidaysPage {
  protected readonly store = inject(AttendanceStore);
  protected readonly states = STATES;
  protected readonly state = signal('BERLIN');
  protected readonly year = signal(new Date().getFullYear());

  constructor() {
    this.load();
  }

  protected load() {
    if (this.year() >= 2000) this.store.loadHolidays(this.year(), this.state());
  }

  protected type(t: string) {
    return ({ PUBLIC: 'Gesetzlich', REGIONAL: 'Regional', MUNICIPAL: 'Kommunal' } as Record<string, string>)[t] ?? t;
  }
}

