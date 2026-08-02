import { Component, EventEmitter, Input, Output } from '@angular/core';
import { UserProfile } from '../data-access/cinema.models';

@Component({
  selector: 'app-user-account-selector',
  template: `
    <section class="account-selector" aria-label="Cuenta activa">
      <div class="account-copy">
        <span class="label">Sesión</span>
        <strong>¿Quién está reservando?</strong>
      </div>
      <div class="account-list">
        @for (profile of profiles; track profile.id) {
          <button
            type="button"
            [class.active]="profile.id === selectedUserId"
            [style.--avatar-accent]="profile.accent"
            (click)="userSelected.emit(profile.id)"
          >
            <span class="avatar" aria-hidden="true">{{ profile.initials }}</span>
            <span class="name">{{ profile.name }}</span>
            @if (profile.id === selectedUserId) {
              <small>Activo</small>
            }
          </button>
        }
      </div>
    </section>
  `,
  styleUrl: './user-account-selector.component.scss',
})
export class UserAccountSelectorComponent {
  @Input({ required: true }) profiles: UserProfile[] = [];
  @Input({ required: true }) selectedUserId = '';
  @Output() userSelected = new EventEmitter<string>();
}
