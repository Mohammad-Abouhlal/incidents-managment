import { Injectable, signal } from '@angular/core';

export interface Toast {
  id: number;
  kind: 'success' | 'error';
  text: string;
}

/** Meldungen für Screenreader (aria-live) und visuelle Rückmeldung. */
@Injectable({ providedIn: 'root' })
export class ToastStore {
  private next = 1;
  readonly toasts = signal<Toast[]>([]);

  success(text: string) {
    this.push('success', text, 5000);
  }

  error(text: string) {
    this.push('error', text, 9000);
  }

  dismiss(id: number) {
    this.toasts.update((list) => list.filter((t) => t.id !== id));
  }

  private push(kind: Toast['kind'], text: string, ms: number) {
    const id = this.next++;
    this.toasts.update((list) => [...list, { id, kind, text }]);
    setTimeout(() => this.dismiss(id), ms);
  }
}

