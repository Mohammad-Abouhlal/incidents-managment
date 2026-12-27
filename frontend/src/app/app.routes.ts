import { Routes } from '@angular/router';
import { adminGuard, authGuard } from './core/http.interceptor';
import { LayoutComponent } from './layout/layout.component';
import { AttendancePage } from './pages/attendance.page';
import { CsvImportPage } from './pages/csv-import.page';
import { DashboardPage } from './pages/dashboard.page';
import { HolidaysPage } from './pages/holidays.page';
import { IncidentsPage } from './pages/incidents.page';
import { LeavePage } from './pages/leave.page';
import { LoginPage } from './pages/login.page';
import { SickPage } from './pages/sick.page';
import { TimePage } from './pages/time.page';
import { UsersPage } from './pages/users.page';

export const routes: Routes = [
  { path: 'login', component: LoginPage, title: 'Anmelden – Aegis Claims' },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardPage, title: 'Übersicht – Aegis Claims' },
      { path: 'time', component: TimePage, title: 'Zeiterfassung – Aegis Claims' },
      { path: 'leave', component: LeavePage, title: 'Urlaub – Aegis Claims' },
      { path: 'sick', component: SickPage, title: 'Krankmeldung – Aegis Claims' },
      { path: 'attendance', component: AttendancePage, title: 'Anwesenheit – Aegis Claims' },
      { path: 'holidays', component: HolidaysPage, title: 'Feiertage – Aegis Claims' },
      { path: 'incidents', component: IncidentsPage, title: 'Incidents – Aegis Claims' },
      { path: 'import', component: CsvImportPage, canActivate: [adminGuard], title: 'CSV-Import – Aegis Claims' },
      { path: 'users', component: UsersPage, canActivate: [adminGuard], title: 'Benutzer – Aegis Claims' },
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
    ],
  },
  { path: '**', redirectTo: '' },
];
