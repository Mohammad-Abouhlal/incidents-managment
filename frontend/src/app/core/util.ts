import { HttpErrorResponse } from '@angular/common/http';

/** Liefert eine lesbare Fehlermeldung aus einer ProblemDetail-Antwort. */
export function errorMessage(error: unknown, fallback = 'Die Aktion ist fehlgeschlagen.'): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'Der Server ist nicht erreichbar.';
    if (error.status === 403) return error.error?.detail ?? 'Dafür fehlt die Berechtigung.';
    return error.error?.detail ?? fallback;
  }
  return fallback;
}

export function isoDate(date: Date): string {
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${m}-${d}`;
}

export function formatMinutes(minutes: number): string {
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return `${h} h ${String(m).padStart(2, '0')} min`;
}

