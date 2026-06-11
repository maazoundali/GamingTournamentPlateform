import { ChangeDetectorRef, Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder, FormGroup,
  ReactiveFormsModule, Validators
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { extractErrorMessage } from '../../../core/utils/error.utils';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent {

  form: FormGroup;
  loading      = false;
  error        = '';
  showPassword = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private cdr:         ChangeDetectorRef 
    
  ) {
    this.form = this.fb.group({
      username: ['', [Validators.required, Validators.minLength(3)]],
      email:    ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      nickname: ['', [Validators.required, Validators.minLength(2)]],
      country:  [''],
      gender:   [''],
      age:      [null, [Validators.min(13), Validators.max(100)]]
    });
  }

  get username() { return this.form.get('username')!; }
  get email()    { return this.form.get('email')!; }
  get password() { return this.form.get('password')!; }
  get nickname() { return this.form.get('nickname')!; }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    this.loading = true;
    this.error   = '';

    this.authService.register(this.form.value).subscribe({
      next: () => this.router.navigate(['/player/dashboard']),
      error: (err) => {
  if (err.status === 400) {
    // Backend validation errors (field-level)
    if (typeof err.error === 'object' && !err.error.message) {
      // Spring @Valid field errors come as { field: message }
      const firstError = Object.values(err.error)[0];
      this.error = firstError as string;
    } else {
      this.error = err.error?.message || 'Registration failed.';
    }
  } else if (err.status === 0) {
    this.error = 'Cannot reach server. Is it running?';
  } else {
    this.error = extractErrorMessage(err, 'Registration failed.');
  }
  this.loading = false;
  this.cdr.detectChanges();
}
    });
  }
}