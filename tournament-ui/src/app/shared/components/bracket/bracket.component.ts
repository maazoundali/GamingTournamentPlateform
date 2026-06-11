import { Component, Input, Output, EventEmitter, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Match, MatchResultRequest } from '../../models/match.model';

export interface BracketRound {
  number: number;
  label: string;
  pairs: MatchPair[];
}

export interface MatchPair {
  upper: Match;
  lower?: Match;
}

@Component({
  selector: 'app-bracket',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './bracket.component.html',
  styleUrls: ['./bracket.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class BracketComponent {

  @Input() set matches(value: Match[]) {
    this._matches = value;
    this.rounds   = this.buildRounds(value);
  }

  @Input() isAdmin = false;
  @Input() resultForms: Record<number, { scoreTeam1: number; scoreTeam2: number; winnerTeamId?: number }> = {};

  @Output() submitResult = new EventEmitter<number>();

  _matches: Match[] = [];
  rounds: BracketRound[] = [];

  // ── Build bracket structure ────────────────────────────

  private buildRounds(matches: Match[]): BracketRound[] {
    const grouped = new Map<number, Match[]>();
    matches.forEach(m => {
      if (!grouped.has(m.round)) grouped.set(m.round, []);
      grouped.get(m.round)!.push(m);
    });

    const sorted = Array.from(grouped.entries()).sort(([a], [b]) => a - b);
    const total  = sorted.length;

    return sorted.map(([num, ms], i) => ({
      number: num,
      label:  this.roundLabel(i, total),
      pairs:  this.toPairs(ms)
    }));
  }

  private toPairs(matches: Match[]): MatchPair[] {
    const pairs: MatchPair[] = [];
    for (let i = 0; i < matches.length; i += 2) {
      pairs.push({ upper: matches[i], lower: matches[i + 1] });
    }
    return pairs;
  }

  private roundLabel(index: number, total: number): string {
    const fromEnd = total - index;
    if (fromEnd === 1) return 'Grand Final';
    if (fromEnd === 2) return 'Semifinal';
    if (fromEnd === 3) return 'Quarterfinal';
    return `Round ${index + 1}`;
  }

  // ── Slot height doubles each round ─────────────────────

  slotHeight(roundIndex: number): number {
    return 96 * Math.pow(2, roundIndex);
  }

  // ── Helpers ────────────────────────────────────────────

  isWinner(match: Match, teamId: number): boolean {
    return match.status === 'COMPLETED' && match.winnerTeamId === teamId;
  }

  isLoser(match: Match, teamId: number): boolean {
    return match.status === 'COMPLETED'
        && match.winnerTeamId != null
        && match.winnerTeamId !== teamId;
  }

  isDraw(form: { scoreTeam1: number; scoreTeam2: number }): boolean {
    return form.scoreTeam1 > 0 && form.scoreTeam1 === form.scoreTeam2;
  }

  champion(): string | null {
    if (!this.rounds.length) return null;
    const finalRound = this.rounds[this.rounds.length - 1];
    const finalMatch = finalRound.pairs[0]?.upper;
    return finalMatch?.status === 'COMPLETED'
      ? (finalMatch.winnerTeamName ?? null)
      : null;
  }

  onSubmit(matchId: number): void {
    this.submitResult.emit(matchId);
  }
}
