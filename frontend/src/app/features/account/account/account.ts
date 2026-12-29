import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatInputModule } from '@angular/material/input';
import { UserService } from '../../../../api/generated';
import { session } from '../../../core/auth';
import { PasswordDialog } from '../password-dialog/password-dialog';
import { AuthCard } from '../../auth/auth-card/auth-card';

@Component({
  selector: 'app-account',
  imports: [ReactiveFormsModule, MatButtonModule, MatInputModule, AuthCard],
  templateUrl: './account.html',
  styleUrl: './account.css',
})
export class Account {
  private users = inject(UserService);
  private router = inject(Router);
  private dialog = inject(MatDialog);
  form = inject(FormBuilder).nonNullable.group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
  });
  message = signal('');

  constructor() {
    this.users.getUser(session.userId).subscribe(user =>
      this.form.reset({ username: user.username, email: user.email }));
  }

  save() {
    this.users.updateProfile(session.userId, this.form.getRawValue()).subscribe({
      next: () => { this.form.markAsPristine(); this.message.set('Changes saved.'); },
      error: () => this.message.set('Not saved. The username or email may already be in use.'),
    });
  }

  changePassword() { this.dialog.open(PasswordDialog, { width: '420px' }); }

  logout() {
    session.clear();
    this.router.navigateByUrl('/login');
  }

  deleteAccount() {
    if (!confirm('Delete your account and all your scores? This cannot be undone.')) return;
    this.users.deleteUser(session.userId).subscribe({
      next: () => this.logout(),
      error: () => this.message.set('The account was not deleted.'),
    });
  }
}
