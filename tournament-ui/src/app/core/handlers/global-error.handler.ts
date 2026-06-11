import { ErrorHandler, Injectable, inject, NgZone } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';

@Injectable()
export class GlobalErrorHandler implements ErrorHandler {

  private snackBar = inject(MatSnackBar);
  private zone     = inject(NgZone);

  handleError(error: unknown): void {
    const msg = error instanceof Error ? error.message : String(error);

    // Angular dev-mode checks (NG0100, NG0200 etc.) are internal diagnostics,
    // not runtime failures — skip the snackbar but still log them.
    if (msg.includes('ExpressionChangedAfterItHasBeenCheckedError')
     || msg.includes('NG0100')
     || msg.includes('NG01')
     || msg.includes('NG02')) {
      console.warn('Angular dev-mode check:', msg);
      return;
    }

    console.error('Unhandled error:', error);

    this.zone.run(() => {
      this.snackBar.open(
        'An unexpected error occurred. Please try again.',
        'Dismiss',
        { duration: 5000, panelClass: ['snack-error'] }
      );
    });
  }
}
