import { Component, Input } from '@angular/core';
import { FeedbackKind } from '../data-access/cinema.models';

@Component({
  selector: 'app-feedback-message',
  template: `
    <p class="feedback" [class]="kind" aria-live="polite">
      <span aria-hidden="true">{{ icon }}</span>
      {{ message }}
    </p>
  `,
  styleUrl: './feedback-message.component.scss',
})
export class FeedbackMessageComponent {
  @Input({ required: true }) message = '';
  @Input({ required: true }) kind: FeedbackKind = 'info';

  get icon() {
    const icons: Record<FeedbackKind, string> = {
      info: 'i',
      success: '✓',
      warning: '!',
      error: '×',
      loading: '...',
    };
    return icons[this.kind];
  }
}
