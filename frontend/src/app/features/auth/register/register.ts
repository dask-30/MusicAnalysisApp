import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { AuthService } from '../../../../api/generated';
import { AuthCard } from '../auth-card/auth-card';

const PASSWORD_RULE = /^(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()]).+$/;

const passwordsMatch = (group: AbstractControl) =>
  group.get('password')!.value === group.get('confirm')!.value ? null : { mismatch: true };

@Component({
  selector: 'app-register',
  imports: [AuthCard, ReactiveFormsModule, RouterLink, MatButtonModule, MatInputModule],
  templateUrl: './register.html',
  styleUrls: ['../auth-form.css'],
})
export class Register {
  private auth = inject(AuthService);
  private router = inject(Router);
  form = inject(FormBuilder).nonNullable.group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.pattern(PASSWORD_RULE)]],
    confirm: ['', Validators.required],
  }, { validators: passwordsMatch });
  error = signal('');

  submit() {
    const { confirm, ...dto } = this.form.getRawValue();
    this.auth.register(dto).subscribe({
      next: () => this.router.navigateByUrl('/login'),
      error: () => this.error.set('The account was not created. Check your details and try again.'),
    });
  }
}
