import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder, FormGroup,
  ReactiveFormsModule, Validators
} from '@angular/forms';
import { AccountService } from '../../../core/services/account.service';
import { AuthService } from '../../../core/services/auth.service';
import { DialogService } from '../../../shared/components/confirm-dialog/dialog.service';
import { PlayerService } from '../../../core/services/player.service';
import { Player } from '../../../shared/models/player.model'; // ✅ adjust path if needed
import { extractErrorMessage } from '../../../core/utils/error.utils';

@Component({
  selector: 'app-admin-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class AdminProfileComponent implements OnInit {

  activeSection: 'password' | 'email' = 'password';

  savingPassword = false;
  savingEmail    = false;

  error      = '';
  successMsg = '';
  actionMsg  = '';
  actionError = '';

  showCurrentPw = false;
  showNewPw     = false;
  showConfirmPw = false;
  showEmailPw   = false;

  currentUsername = '';
  currentEmail    = '';

  passwordForm: FormGroup;
  emailForm: FormGroup;
  resetForm: FormGroup;

  resetingPlayerId: number | null = null;
  resetingPlayerName = '';

  constructor(
    private playerService:  PlayerService,
    private accountService: AccountService,
    private authService:    AuthService, // ✅ FIXED
    private dialogService:  DialogService,
    private fb:             FormBuilder,
    private cdr:            ChangeDetectorRef
  ) {

    // ✅ Password form
    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    });

    // ✅ Email form
    this.emailForm = this.fb.group({
      newEmail: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });

    // ✅ Reset form
    this.resetForm = this.fb.group({
      newPassword: ['', [Validators.required, Validators.minLength(6)]]
    });
  }

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    this.currentUsername = user?.username ?? '';
    this.currentEmail    = user?.email ?? '';
  }

  setSection(s: 'password' | 'email'): void {
    // Defer to keep the *ngIf view creation outside the current CD cycle,
    // preventing ExpressionChangedAfterItHasBeenCheckedError in dev mode.
    setTimeout(() => {
      this.activeSection = s;
      this.clearMessages();
      this.cdr.detectChanges();
    });
  }

  onChangePassword(): void {
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    const { newPassword, confirmPassword } = this.passwordForm.value;

    if (newPassword !== confirmPassword) {
      this.error = 'Passwords do not match.';
      return;
    }

    this.savingPassword = true;
    this.clearMessages();

    this.accountService.changePassword(this.passwordForm.value)
      .subscribe({
        next: () => {
          this.successMsg = '✅ Password changed successfully!';
          this.savingPassword = false;
          this.passwordForm.reset();
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.error = extractErrorMessage(err, 'Failed.');
          this.savingPassword = false;
          this.cdr.detectChanges();
        }
      });
  }

  onChangeEmail(): void {
    if (this.emailForm.invalid) {
      this.emailForm.markAllAsTouched();
      return;
    }

    this.savingEmail = true;
    this.clearMessages();

    this.accountService.changeEmail(this.emailForm.value).subscribe({
      next: () => {
        this.successMsg = '✅ Email changed! You will be logged out shortly.';
        this.savingEmail = false;
        this.emailForm.reset();
        setTimeout(() => this.authService.logout(), 2000);
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error = extractErrorMessage(err, 'Failed.');
        this.savingEmail = false;
        this.cdr.detectChanges();
      }
    });
  }

  getPasswordStrength(password: string): {
    percent: number; label: string; class: string
  } {
    if (!password) return { percent: 0, label: '', class: '' };

    let score = 0;
    if (password.length >= 6) score++;
    if (password.length >= 10) score++;
    if (/[A-Z]/.test(password)) score++;
    if (/[0-9]/.test(password)) score++;
    if (/[^A-Za-z0-9]/.test(password)) score++;

    if (score <= 1) return { percent: 20, label: 'Weak', class: 'weak' };
    if (score <= 2) return { percent: 40, label: 'Fair', class: 'fair' };
    if (score <= 3) return { percent: 60, label: 'Good', class: 'good' };
    if (score <= 4) return { percent: 80, label: 'Strong', class: 'strong' };

    return { percent: 100, label: 'Very Strong', class: 'very-strong' };
  }

  // 🔐 Admin reset password
  openResetPassword(player: Player): void {
    this.resetingPlayerId   = player.id;
    this.resetingPlayerName = player.nickname;
    this.resetForm.reset();
    this.clearMessages();
  }

  closeResetForm(): void {
    this.resetingPlayerId   = null;
    this.resetingPlayerName = '';
    this.resetForm.reset();
  }

  submitResetPassword(): void {
    if (this.resetForm.invalid || !this.resetingPlayerId) return;

    this.accountService
      .resetPlayerPassword(this.resetingPlayerId, this.resetForm.value)
      .subscribe({
        next: () => {
          this.actionMsg = `Password reset for "${this.resetingPlayerName}".`;
          this.closeResetForm();
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.actionError = err.error?.message || 'Reset failed.';
          this.cdr.detectChanges();
        }
      });
  }

  clearMessages(): void {
    this.successMsg = '';
    this.error      = '';
    this.actionMsg  = '';
    this.actionError = '';
  }
}