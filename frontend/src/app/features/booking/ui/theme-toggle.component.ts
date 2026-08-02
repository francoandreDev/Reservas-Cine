import { Component, inject } from '@angular/core';
import { ThemeService } from '../../../core/theme/theme.service';

@Component({
  selector: 'app-theme-toggle',
  template: `
    <button type="button" class="theme-toggle" [attr.aria-pressed]="theme.theme() === 'dark'" (click)="theme.toggleTheme()">
      <span class="toggle-track"><span class="toggle-thumb"></span></span>
      {{ theme.theme() === 'dark' ? 'Oscuro' : 'Claro' }}
    </button>
  `,
  styleUrl: './theme-toggle.component.scss',
})
export class ThemeToggleComponent {
  protected readonly theme = inject(ThemeService);
}
