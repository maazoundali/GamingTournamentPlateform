import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder, FormGroup,
  ReactiveFormsModule, Validators
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  PlayerService,
  UpdateProfileRequest
} from '../../../core/services/player.service';
import { AccountService } from '../../../core/services/account.service';
import { AuthService } from '../../../core/services/auth.service';
import { Player } from '../../../shared/models/player.model';
import { extractErrorMessage } from '../../../core/utils/error.utils';
import { LoadingSpinner } from '../../../shared/components/loading-spinner/loading-spinner.component';

type Section = 'profile' | 'password' | 'email';

@Component({
  selector: 'app-player-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, LoadingSpinner],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class Profile implements OnInit {

  player: Player | null = null;
  activeSection: Section = 'profile';

  profileForm:  FormGroup;
  passwordForm: FormGroup;
  emailForm:    FormGroup;

  loading           = true;
  savingProfile     = false;
  savingPassword    = false;
  savingEmail       = false;

  error         = '';
  successMsg    = '';
  previewAvatar = '';

  showCurrentPw  = false;
  showNewPw      = false;
  showConfirmPw  = false;
  showEmailPw    = false;

  constructor(
    private playerService:  PlayerService,
    private accountService: AccountService,
    public  authService:    AuthService,
    private fb:             FormBuilder,
    private cdr:            ChangeDetectorRef
  ) {
    this.profileForm = this.fb.group({
      nickname:  ['', [Validators.required,
                       Validators.minLength(2),
                       Validators.maxLength(50)]],
      country:   [''],
      gender:    [''],
      age:       [null, [Validators.min(13), Validators.max(100)]],
      avatarUrl: ['']
    });

    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword:     ['', [Validators.required,
                             Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    });

    this.emailForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newEmail:        ['', [Validators.required, Validators.email]]
    });
  }

  ngOnInit(): void { this.loadProfile(); }

  loadProfile(): void {
    this.loading = true;
    this.playerService.getMyProfile().subscribe({
      next: (p) => {
        this.player  = p;
        this.loading = false;
        this.profileForm.patchValue({
          nickname:  p.nickname,
          country:   p.country   ?? '',
          gender:    p.gender    ?? '',
          age:       p.age       ?? null,
          avatarUrl: p.avatarUrl ?? ''
        });
        this.previewAvatar = p.avatarUrl ?? '';
        this.cdr.detectChanges();
      },
      error: () => {
        this.error   = 'Failed to load profile.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  setSection(s: Section): void {
    this.activeSection = s;
    this.clearMessages();
    this.passwordForm.reset();
    this.emailForm.reset();
  }

  onAvatarUrlChange(): void {
    this.previewAvatar = this.profileForm.get('avatarUrl')?.value ?? '';
  }



  getPasswordStrength(password: string): {
  percent: number; label: string; class: string
  }  {
  if (!password) return { percent: 0, label: '', class: '' };

  let score = 0;
  if (password.length >= 6)  score++;
  if (password.length >= 10) score++;
  if (/[A-Z]/.test(password)) score++;
  if (/[0-9]/.test(password)) score++;
  if (/[^A-Za-z0-9]/.test(password)) score++;

  if (score <= 1) return { percent: 20,  label: 'Weak',   class: 'weak'   };
  if (score <= 2) return { percent: 40,  label: 'Fair',   class: 'fair'   };
  if (score <= 3) return { percent: 60,  label: 'Good',   class: 'good'   };
  if (score <= 4) return { percent: 80,  label: 'Strong', class: 'strong' };
  return               { percent: 100, label: 'Very Strong', class: 'very-strong' };
}

  // ── Save Profile ───────────────────────────────────────

  onSaveProfile(): void {
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched(); return;
    }
    this.savingProfile = true;
    this.clearMessages();

    const request: UpdateProfileRequest = {
      nickname:  this.profileForm.value.nickname,
      country:   this.profileForm.value.country   || undefined,
      gender:    this.profileForm.value.gender     || undefined,
      age:       this.profileForm.value.age        || undefined,
      avatarUrl: this.profileForm.value.avatarUrl  || undefined
    };

    this.playerService.updateMyProfile(request).subscribe({
      next: (updated) => {
        this.player     = updated;
        this.successMsg = '✅ Profile updated successfully!';
        this.savingProfile = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error = extractErrorMessage(err, 'Update Failed.');
        this.savingProfile = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ── Change Password ────────────────────────────────────

  onChangePassword(): void {
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched(); return;
    }

    const { newPassword, confirmPassword } = this.passwordForm.value;
    if (newPassword !== confirmPassword) {
      this.error = 'New password and confirmation do not match.';
      return;
    }

    this.savingPassword = true;
    this.clearMessages();

    this.accountService.changePassword(this.passwordForm.value)
      .subscribe({
        next: () => {
          this.successMsg    = '✅ Password changed successfully!';
          this.savingPassword = false;
          this.passwordForm.reset();
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.error = extractErrorMessage(err, 'Failed to change password.');
          this.savingPassword = false;
          this.cdr.detectChanges();
        }
      });
  }

  // ── Change Email ───────────────────────────────────────

  onChangeEmail(): void {
    if (this.emailForm.invalid) {
      this.emailForm.markAllAsTouched(); return;
    }

    this.savingEmail = true;
    this.clearMessages();

    this.accountService.changeEmail(this.emailForm.value).subscribe({
      next: () => {
        this.successMsg  = '✅ Email changed successfully! Please log in again.';
        this.savingEmail = false;
        this.emailForm.reset();
        // Force re-login since email changed
        setTimeout(() => this.authService.logout(), 2000);
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error       = err.error?.message || 'Failed to change email.';
        this.savingEmail = false;
        this.cdr.detectChanges();
      }
    });
  }

  get nickname()  { return this.profileForm.get('nickname')!; }
  get avatarUrl() { return this.profileForm.get('avatarUrl')!; }

  getInitial(): string {
    return this.player?.nickname?.charAt(0).toUpperCase() ?? '?';
  }

  clearMessages(): void {
    this.successMsg = '';
    this.error      = '';
  }
}