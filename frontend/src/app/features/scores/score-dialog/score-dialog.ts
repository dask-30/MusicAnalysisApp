import { HttpClient } from '@angular/common/http';
import { Component, inject, OnDestroy, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef,MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { ScoreResponseDto } from '../../../../api/generated';
import { session } from '../../../core/auth';
import {CameraDialog} from '../camera-dialog/camera-dialog';

interface Photo { file: File; url: string; }

@Component({
  selector: 'app-score-dialog',
  imports: [ReactiveFormsModule, MatButtonModule, MatDialogModule, MatIconModule,
    MatInputModule, MatProgressBarModule],
  templateUrl: './score-dialog.html',
  styleUrl: './score-dialog.css',
})
export class ScoreDialog implements OnDestroy {
  private http = inject(HttpClient);
  private ref = inject(MatDialogRef);
  score = inject<ScoreResponseDto | null>(MAT_DIALOG_DATA);
  form = inject(FormBuilder).nonNullable.group({
    title: [this.score?.title ?? '', Validators.required],
    composer: [this.score?.composer ?? '', Validators.required],
  });
  mode = signal<'file' | 'photos'>('file');
  file = signal<File | null>(null);
  photos = signal<Photo[]>([]);
  busy = signal(false);
  error = signal('');

  private dialog = inject(MatDialog);

  takePhoto(input: HTMLInputElement) {
    if (matchMedia('(pointer: coarse)').matches) { input.click(); return; } // phone or tablet
    this.dialog.open(CameraDialog, { width: '640px' }).afterClosed().subscribe(file => {
      if (file) this.photos.update(list => [...list, { file, url: URL.createObjectURL(file) }].slice(0, 10));
    });
  }


  get missingContent() {
    return this.mode() === 'photos' ? !this.photos().length : !this.score && !this.file();
  }

  pickFile(input: HTMLInputElement) {
    this.mode.set('file');
    this.file.set(input.files?.[0] ?? null);
  }

  addPhotos(input: HTMLInputElement) {
    const added = Array.from(input.files ?? [], file => ({ file, url: URL.createObjectURL(file) }));
    this.photos.update(list => [...list, ...added].slice(0, 10));
    input.value = ''; // lets the same photo be picked again
  }

  move(index: number, step: number) {
    this.photos.update(list => {
      const next = [...list];
      [next[index], next[index + step]] = [next[index + step], next[index]];
      return next;
    });
  }

  remove(photo: Photo) {
    URL.revokeObjectURL(photo.url);
    this.photos.update(list => list.filter(p => p !== photo));
  }

  save() {
    const body = new FormData();
    const { title, composer } = this.form.getRawValue();
    body.append('title', title);
    body.append('composer', composer);
    body.append('ownerId', String(session.userId));

    const usePhotos = this.mode() === 'photos';
    if (usePhotos) this.photos().forEach(p => body.append('photos', p.file));
    else if (this.file()) body.append('file', this.file()!);

    const url = (this.score ? `/api/scores/${this.score.id}` : '/api/scores')
      + (usePhotos ? '/photos' : '');
    const request = this.score ? this.http.put(url, body) : this.http.post(url, body);

    this.busy.set(true);
    this.error.set('');
    this.ref.disableClose = true;
    request.subscribe({
      next: () => this.ref.close(true),
      error: err => {
        this.busy.set(false);
        this.ref.disableClose = false;
        this.error.set(err.status === 422
          ? 'We couldn’t read sheet music in these files. Try a sharp, well-lit photo of the whole page.'
          : 'The score was not saved. Please try again.');
      },
    });
  }
  clearFile(input: HTMLInputElement) {
    this.file.set(null);
    input.value = ''; // so the same file can be picked again
  }
  ngOnDestroy() { this.photos().forEach(p => URL.revokeObjectURL(p.url)); }
}
