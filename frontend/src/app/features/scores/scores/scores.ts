import { Component, inject, signal, computed } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { ScoreResponseDto, ScoreService } from '../../../../api/generated';
import { session } from '../../../core/auth';
import { ScoreDialog } from '../score-dialog/score-dialog';
import { ScoreViewer } from '../score-viewer/score-viewer';

@Component({
  selector: 'app-scores',
  imports: [MatButtonModule, MatIconModule, MatListModule, MatSidenavModule, ScoreViewer],
  templateUrl: './scores.html',
  styleUrl: './scores.css',
})
export class Scores {
  private api = inject(ScoreService);
  private dialog = inject(MatDialog);
  scores = signal<ScoreResponseDto[]>([]);
  selected = signal<ScoreResponseDto | null>(null);
  query = signal('');
  filtered = computed(() => {
    const q = this.query().trim().toLowerCase();
    return this.scores().filter(s => (s.title ?? '').toLowerCase().includes(q));
  });


  constructor() { this.load(); }

  load() {
    this.api.getScores(session.userId, 0, 100).subscribe(page => {
      this.scores.set(page.content ?? []);
      this.selected.update(cur => this.scores().find(s => s.id === cur?.id) ?? null);
    });
  }

  edit(score: ScoreResponseDto | null) {
    this.dialog.open(ScoreDialog, { data: score, width: '420px' })
      .afterClosed().subscribe(saved => saved && this.load());
  }

  remove(score: ScoreResponseDto) {
    if (confirm(`Delete "${score.title}"?`)) this.api.deleteScore(score.id!).subscribe(() => this.load());
  }
}
