import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef, DestroyRef, HostListener, ElementRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth.service';
import { AuthResponse } from '../../models/user.model';
import { NotificationBellComponent } from '../notification-bell/notification-bell.component';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, NotificationBellComponent],
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NavbarComponent implements OnInit {

  currentUser: AuthResponse | null = null;
  dropdownOpen = false;
  mobileOpen   = false;

  private destroyRef = inject(DestroyRef);

  constructor(
    public  authService: AuthService,
    private router:      Router,
    private cdr:         ChangeDetectorRef,
    private elementRef:  ElementRef
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(user => {
        this.currentUser = user;
        this.cdr.markForCheck();
      });
  }

  toggleDropdown(event: MouseEvent): void {
    event.stopPropagation();
    this.dropdownOpen = !this.dropdownOpen;
    this.cdr.markForCheck();
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: Event): void {
    if (!this.dropdownOpen) return;

    const clickInside = this.elementRef.nativeElement.contains(event.target);
    if (!clickInside) {
      this.dropdownOpen = false;
      this.cdr.markForCheck();
    }
  }

  goToProfile(): void {
    this.dropdownOpen = false;
    if (this.authService.isAdmin()) {
      this.router.navigate(['/admin/profile']);
    } else {
      this.router.navigate(['/player/profile']);
    }
  }

  logout(): void {
    this.dropdownOpen = false;
    this.authService.logout();
  }

  toggleMobile(): void {
    this.mobileOpen = !this.mobileOpen;
    this.cdr.markForCheck();
  }

  closeMobile(): void {
    this.mobileOpen = false;
    this.cdr.markForCheck();
  }
}