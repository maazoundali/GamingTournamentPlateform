import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-skeleton-card',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="skeleton-grid">
      <div class="skeleton-card" *ngFor="let i of items">
        <div class="sk-row">
          <div class="sk-block sk-badge"></div>
          <div class="sk-block sk-badge sk-badge--sm"></div>
        </div>
        <div class="sk-block sk-title"></div>
        <div class="sk-block sk-subtitle"></div>
        <div class="sk-row sk-row--gap">
          <div class="sk-block sk-stat"></div>
          <div class="sk-block sk-stat"></div>
        </div>
        <div class="sk-block sk-bar"></div>
        <div class="sk-row sk-footer">
          <div class="sk-block sk-text-sm"></div>
          <div class="sk-block sk-text-sm"></div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .skeleton-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
      gap: 1.25rem;
    }

    .skeleton-card {
      background: var(--dark-3);
      border: 1px solid var(--border);
      border-radius: 8px;
      padding: 1.5rem;
      display: flex;
      flex-direction: column;
      gap: 0.875rem;
    }

    .sk-block {
      background: linear-gradient(
        90deg,
        var(--dark-4) 25%,
        var(--dark-5) 50%,
        var(--dark-4) 75%
      );
      background-size: 200% 100%;
      border-radius: 4px;
      animation: shimmer 1.4s infinite ease-in-out;
    }

    .sk-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .sk-row--gap { gap: 1.5rem; }

    .sk-footer {
      padding-top: 0.75rem;
      border-top: 1px solid var(--border);
      margin-top: auto;
    }

    .sk-badge      { height: 18px; width: 80px; border-radius: 3px; }
    .sk-badge--sm  { width: 60px; }
    .sk-title      { height: 22px; width: 75%; }
    .sk-subtitle   { height: 16px; width: 40%; border-radius: 3px; }
    .sk-stat       { height: 14px; flex: 1; }
    .sk-bar        { height: 3px; border-radius: 2px; }
    .sk-text-sm    { height: 12px; width: 80px; }

    @keyframes shimmer {
      0%   { background-position:  200% 0; }
      100% { background-position: -200% 0; }
    }
  `]
})
export class SkeletonCardComponent {
  @Input() count = 6;
  get items() { return Array(this.count); }
}
