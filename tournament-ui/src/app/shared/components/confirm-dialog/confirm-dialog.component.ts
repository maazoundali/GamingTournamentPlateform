import {
  Component, Input, Output,
  EventEmitter, OnInit
} from '@angular/core';
import { CommonModule } from '@angular/common';

export type DialogType = 'danger' | 'warning' | 'info';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './confirm-dialog.component.html',
  styleUrls: ['./confirm-dialog.component.scss']
})
export class ConfirmDialogComponent {

  @Input() visible  = false;
  @Input() title    = 'Are you sure?';
  @Input() message  = '';
  @Input() confirmLabel = 'Confirm';
  @Input() cancelLabel  = 'Cancel';
  @Input() type: DialogType = 'danger';

  @Output() confirmed = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  get icon(): string {
    return {
      danger:  '🗑️',
      warning: '⚠️',
      info:    'ℹ️'
    }[this.type];
  }

  onConfirm(): void {
    this.confirmed.emit();
    this.visible = false;
  }

  onCancel(): void {
    this.cancelled.emit();
    this.visible = false;
  }

  onBackdropClick(event: MouseEvent): void {
    if ((event.target as HTMLElement).classList.contains('dialog-backdrop')) {
      this.onCancel();
    }
  }
}
