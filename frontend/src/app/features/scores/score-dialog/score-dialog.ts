import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatInputModule } from '@angular/material/input';
import { ScoreResponseDto } from '../../../../api/generated';
import { session } from '../../../core/auth';

@Component({
  selector: 'app-score-dialog',
  imports: [ReactiveFormsModule, MatButtonModule, MatDialogModule, MatInputModule],
  templateUrl: './score-dialog.html',
  styleUrl: './score-dialog.css',
})
export class ScoreDialog {
  private http = inject(HttpClient);
  private ref = inject(MatDialogRef);
  score = inject<ScoreResponseDto | null>(MAT_DIALOG_DATA);
  form = inject(FormBuilder).nonNullable.group({
    title: [this.score?.title ?? '', Validators.required],
    composer: [this.score?.composer ?? '', Validators.required],
  });
  file?: File;
  error = signal('');

  pick(e: Event) { this.file = (e.target as HTMLInputElement).files?.[0]; }

  // Field names must match ScoreRequestDto
  save() {
    const body = new FormData();
    const { title, composer } = this.form.getRawValue();
    body.append('title', title);
    body.append('composer', composer);
    body.append('ownerId', String(session.userId));
    if (this.file) body.append('file', this.file);
    const request = this.score
      ? this.http.put(`/api/scores/${this.score.id}`, body)
      : this.http.post('/api/scores', body);
    request.subscribe({
      next: () => this.ref.close(true),
      error: () => this.error.set('The score was not saved. Check the fields and file.'),
    });
  }
}
