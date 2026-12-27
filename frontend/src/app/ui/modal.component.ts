import { Component, ElementRef, effect, input, output, viewChild } from '@angular/core';
import { IconComponent } from './icon.component';

/**
 * Barrierefreier Dialog auf Basis des nativen <dialog>-Elements:
 * Fokusfalle, ESC zum Schließen und Rückgabe des Fokus erledigt der Browser.
 */
@Component({
  selector: 'app-modal',
  imports: [IconComponent],
  template: `
    <dialog
      #dialog
      class="modal"
      [attr.aria-labelledby]="titleId"
      (close)="closed.emit()"
      (click)="onBackdrop($event)"
    >
      <div class="flex items-start justify-between gap-4 border-b border-slate-200 px-6 py-4">
        <h2 [id]="titleId" class="text-lg font-semibold text-slate-900">{{ heading() }}</h2>
        <button type="button" class="btn-icon" (click)="dialog.close()" aria-label="Dialog schließen">
          <app-icon name="x" />
        </button>
      </div>
      <div class="px-6 py-5">
        @if (isOpen()) {
          <ng-content />
        }
      </div>
    </dialog>
  `,
})
export class ModalComponent {
  readonly heading = input.required<string>();
  readonly isOpen = input(false);
  readonly closed = output<void>();
  protected readonly titleId = 'modal-title-' + Math.random().toString(36).slice(2, 8);
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  constructor() {
    effect(() => {
      const el = this.dialog().nativeElement;
      if (this.isOpen() && !el.open) el.showModal();
      if (!this.isOpen() && el.open) el.close();
    });
  }

  protected onBackdrop(event: MouseEvent) {
    if (event.target === this.dialog().nativeElement) this.dialog().nativeElement.close();
  }
}

