import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatInputModule } from '@angular/material/input';
import { UserService } from '../../../../api/generated';
import { session } from '../../../core/auth';

@Component({
  selector: 'app-password-dialog',
  imports: [ReactiveFormsModule, MatButtonModule, MatDialogModule, MatInputModule],
  templateUrl: './password-dialog.html',
  styleUrl: './password-dialog.css',
})
export class PasswordDialog {
  private users = inject(UserService);
  private ref = inject(MatDialogRef);
  form = inject(FormBuilder).nonNullable.group({
    oldPassword: ['', Validators.required],
    newPassword: ['', [Validators.required,
      Validators.pattern(/^(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()]).+$/)]],
    confirm: ['', Validators.required],
  });
  error = signal('');

  get matches() {
    const { newPassword, confirm } = this.form.getRawValue();
    return newPassword === confirm;
  }

  save() {
    const { confirm, ...dto } = this.form.getRawValue();
    this.users.changePassword(session.userId, dto).subscribe({
      next: () => this.ref.close(),
      error: () => this.error.set('Password not changed. Check your old password.'),
    });
  }
}
