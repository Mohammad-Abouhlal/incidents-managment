import { Component, input } from '@angular/core';

/** Einheitlicher Seitenkopf mit Überschrift (h1) und optionalen Aktionen. */
@Component({
  selector: 'app-page-header',
  template: `
    <div class="mb-6 flex flex-wrap items-end justify-between gap-4">
      <div>
        <h1 id="page-title" tabindex="-1" class="text-2xl font-bold tracking-tight text-slate-900">{{ title() }}</h1>
        @if (subtitle()) {
          <p class="mt-1 text-slate-600">{{ subtitle() }}</p>
        }
      </div>
      <div class="flex flex-wrap items-center gap-3"><ng-content /></div>
    </div>
  `,
})
export class PageHeaderComponent {
  readonly title = input.required<string>();
  readonly subtitle = input('');
}

