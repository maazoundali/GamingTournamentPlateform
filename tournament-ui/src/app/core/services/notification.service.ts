import { Injectable, inject } from '@angular/core';
import { MatSnackBar, MatSnackBarConfig } from '@angular/material/snack-bar';

@Injectable({ providedIn: 'root' })
export class NotificationService {

  private snackBar = inject(MatSnackBar);

  success(message: string, duration = 3000): void {
    this.open(message, 'snack-success', duration);
  }

  error(message: string, duration = 5000): void {
    this.open(message, 'snack-error', duration);
  }

  info(message: string, duration = 3000): void {
    this.open(message, 'snack-info', duration);
  }

  private open(message: string, panelClass: string, duration: number): void {
    const config: MatSnackBarConfig = {
      duration,
      panelClass: [panelClass],
      horizontalPosition: 'right',
      verticalPosition: 'top'
    };
    this.snackBar.open(message, 'x', config);
  }
}
