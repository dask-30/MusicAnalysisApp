import { afterNextRender, Component, DestroyRef, effect, ElementRef, inject, input, signal, viewChild } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import * as alphaTab from '@coderline/alphatab';
import { ScoreResponseDto, ScoreService } from '../../../../api/generated';

@Component({
  selector: 'app-score-viewer',
  imports: [MatButtonModule, MatIconModule],
  templateUrl: './score-viewer.html',
  styleUrl: './score-viewer.css',
})
export class ScoreViewer {
  score = input.required<ScoreResponseDto>();
  private paper = viewChild.required<ElementRef<HTMLElement>>('paper');
  private sheet = viewChild.required<ElementRef<HTMLElement>>('sheet');
  private files = inject(ScoreService);
  private api = signal<alphaTab.AlphaTabApi | undefined>(undefined);
  ready = signal(false);
  playing = signal(false);

  constructor() {
    afterNextRender(() => {
      const api = new alphaTab.AlphaTabApi(this.sheet().nativeElement, {
        display: { resources: { secondaryGlyphColor: '#000000' } },
        core: { fontDirectory: '/font/' },
        player: {
          enablePlayer: true, enableCursor: true,
          soundFont: '/soundfont/sonivox.sf3',
          scrollElement: this.paper().nativeElement,
        },
      });
      api.scoreLoaded.on(s => api.renderTracks(s.tracks)); // show every part
      api.playerReady.on(() => this.ready.set(true));
      api.playerStateChanged.on(e => this.playing.set(e.state === alphaTab.synth.PlayerState.Playing));
      this.api.set(api);
    });

    effect(onCleanup => {
      const api = this.api();
      const id = this.score().id!;
      if (!api) return;
      api.stop();
      const sub = this.files.getScoreFile(id).subscribe(async blob => api.load(await blob.arrayBuffer()));
      onCleanup(() => sub.unsubscribe());
    });

    inject(DestroyRef).onDestroy(() => this.api()?.destroy());
  }

  toggle() { this.api()?.playPause(); }
  restart() { this.api()?.stop(); this.api()?.play(); }
}
