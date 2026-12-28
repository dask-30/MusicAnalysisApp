import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatInputModule } from '@angular/material/input';
import { AuthService } from '../../../../api/generated';
import { session } from '../../../core/auth';
import { AuthCard } from '../auth-card/auth-card';

@Component({
  selector: 'app-login',
  imports: [AuthCard, ReactiveFormsModule, RouterLink, MatButtonModule, MatCheckboxModule, MatInputModule],
  templateUrl: './login.html',
  styleUrls: ['../auth-form.css'],
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);
  form = inject(FormBuilder).nonNullable.group({
    identifier: ['', Validators.required],
    password: ['', Validators.required],
    remember: false,
  });
  error = signal('');

  submit() {
    const { remember, ...credentials } = this.form.getRawValue();
    this.auth.login(credentials).subscribe({
      next: res => {
        session.save(res.token!, res.userId!, remember);
        this.router.navigateByUrl('/');
      },
      error: () => this.error.set('Login failed. Check your details and try again.'),
    });
  }
}
