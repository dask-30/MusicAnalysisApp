import { afterNextRender, Component, ElementRef, inject, OnDestroy, signal, viewChild } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';

@Component({
  selector: 'app-camera-dialog',
  imports: [MatButtonModule, MatDialogModule],
  templateUrl: './camera-dialog.html',
  styleUrl: './camera-dialog.css',
})
export class CameraDialog implements OnDestroy {
  private ref = inject<MatDialogRef<CameraDialog, File>>(MatDialogRef);
  private video = viewChild.required<ElementRef<HTMLVideoElement>>('video');
  private stream?: MediaStream;
  private closed = false;
  ready = signal(false);
  error = signal('');

  constructor() {
    afterNextRender(() => this.start());
  }

  private async start() {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: 'environment', width: { ideal: 2560 }, height: { ideal: 1440 } },
      });
      this.stream = stream;
      if (this.closed) this.stop(); // dialog was closed while asking permission
      else this.video().nativeElement.srcObject = stream;
    } catch {
      this.error.set('No camera available. Check that you allowed access.');
    }
  }

  capture() {
    const video = this.video().nativeElement;
    const canvas = document.createElement('canvas');
    canvas.width = video.videoWidth;
    canvas.height = video.videoHeight;
    canvas.getContext('2d')!.drawImage(video, 0, 0);
    canvas.toBlob(blob => {
      if (blob) this.ref.close(new File([blob], `photo-${Date.now()}.jpg`, { type: 'image/jpeg' }));
    }, 'image/jpeg', 0.95);
  }

  private stop() { this.stream?.getTracks().forEach(track => track.stop()); }

  ngOnDestroy() {
    this.closed = true;
    this.stop();
  }
}
