import { Injectable } from '@angular/core';
import { Subject, Observable } from 'rxjs';
import { DialogType } from './confirm-dialog.component';

export interface DialogConfig {
  title:         string;
  message?:      string;
  confirmLabel?: string;
  cancelLabel?:  string;
  type?:         DialogType;
}

@Injectable({ providedIn: 'root' })
export class DialogService {

  private resultSubject = new Subject<boolean>();
  private configSubject = new Subject<DialogConfig | null>();

  // Components subscribe to this to show/hide dialog
  config$ = this.configSubject.asObservable();

  // Show dialog and return observable that resolves to true/false
  confirm(config: DialogConfig): Observable<boolean> {
    this.configSubject.next(config);
    return new Observable(observer => {
      const sub = this.resultSubject.subscribe(result => {
        observer.next(result);
        observer.complete();
        sub.unsubscribe();
      });
    });
  }

  resolve(result: boolean): void {
    this.configSubject.next(null);
    this.resultSubject.next(result);
  }
}