import { Component, OnInit, OnDestroy, inject } from '@angular/core';
import { RouterOutlet, Router, NavigationEnd } from '@angular/router';
import { CommonModule } from '@angular/common';
import { filter } from 'rxjs/operators';
import { NavbarComponent } from
  './shared/components/navbar/navbar.component';
import { Footer } from
  './shared/components/footer/footer.component';
import { ConfirmDialogComponent } from
  './shared/components/confirm-dialog/confirm-dialog.component';
import { DialogService, DialogConfig } from
  './shared/components/confirm-dialog/dialog.service';
import { ScrollToTopService } from
  './core/services/scroll-to-top.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NavbarComponent, Footer,
            CommonModule, ConfirmDialogComponent],
  template: `
    <app-navbar *ngIf="!isAuthPage" />
    <main [class.auth-main]="isAuthPage">
      <router-outlet />
    </main>
    <app-footer *ngIf="!isAuthPage" />

    <app-confirm-dialog
      *ngIf="dialogConfig"
      [visible]="true"
      [title]="dialogConfig.title"
      [message]="dialogConfig.message || ''"
      [confirmLabel]="dialogConfig.confirmLabel || 'Confirm'"
      [cancelLabel]="dialogConfig.cancelLabel || 'Cancel'"
      [type]="dialogConfig.type || 'danger'"
      (confirmed)="dialogService.resolve(true)"
      (cancelled)="dialogService.resolve(false)">
    </app-confirm-dialog>
  `,
  styles: [`
    main { min-height: calc(100vh - 64px); }
    main.auth-main { min-height: 100vh; }
  `]
})
export class AppComponent implements OnInit, OnDestroy {

  dialogConfig: DialogConfig | null = null;
  isAuthPage = false;

  private sub!: Subscription;
  private routerSub!: Subscription;

  public  dialogService = inject(DialogService);
  private scrollToTop   = inject(ScrollToTopService);
  private router        = inject(Router);

  ngOnInit(): void {
    this.scrollToTop.init();

    this.sub = this.dialogService.config$.subscribe(config => {
      this.dialogConfig = config;
    });

    // Hide navbar + footer on auth pages
    this.routerSub = this.router.events
      .pipe(filter(e => e instanceof NavigationEnd))
      .subscribe((e: NavigationEnd) => {
        this.isAuthPage = e.urlAfterRedirects.startsWith('/auth/');
      });
  }

  ngOnDestroy(): void {
    this.sub.unsubscribe();
    this.routerSub?.unsubscribe();
  }
}
